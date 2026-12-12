package autorent.AutoRentGraphQL.controller;

import java.util.List;

import javax.naming.NamingException;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import autorent.AutoRentGraphQL.dto.DashboardDTO;
import autorent.AutoRentGraphQL.dto.VehicleFilterDTO;
import autorent.AutoRentGraphQL.dto.VehicleInputDTO;
import autorent.AutoRentGraphQL.service.EjbService;
import autorent.AutoRentGraphQL.utils.ValidationUtils;
import br.autorent.enums.VehicleCategory;
import br.autorent.enums.VehicleStatus;
import br.autorent.model.Agency;
import br.autorent.model.Rental;
import br.autorent.model.Vehicle;
import br.autorent.sessionbeans.interfaces.IAgency;
import br.autorent.sessionbeans.interfaces.IFleetStatus;
import br.autorent.sessionbeans.interfaces.IRental;
import br.autorent.sessionbeans.interfaces.IVehicle;

/**
 * Controller GraphQL responsável pelas consultas agregadas e mutações de veículos.
 * Reutiliza diretamente os EJBs remotos do sistema AutoRent sem acessar JPA diretamente.
 */
@Controller
public class AutoRentGraphQlController {

	/**
	 * Busca um veículo pela placa, retornando seus dados e a agência vinculada.
	 *
	 * @param licensePlate placa do veículo
	 * @return veículo encontrado ou {@code null} se não existir
	 * @throws NamingException se ocorrer erro no lookup JNDI
	 */
	@QueryMapping
	public Vehicle vehicleByLicensePlate(@Argument String licensePlate) throws NamingException {
		
		IVehicle vehicleBean = EjbService.getVehicleBean();
		List<Vehicle> result = vehicleBean.searchByField("licensePlate", licensePlate);
		
		return result.isEmpty() ? null : result.get(0);
	}

	/**
	 * Lista os veículos disponíveis aplicando filtros opcionais combináveis de agência e categoria.
	 *
	 * @param filter filtros opcionais de busca
	 * @return lista de veículos disponíveis
	 * @throws NamingException se ocorrer erro no lookup JNDI
	 */
	@QueryMapping
	public List<Vehicle> availableVehicles(@Argument VehicleFilterDTO filter) throws NamingException {
		
		IVehicle vehicleBean = EjbService.getVehicleBean();

		Long agencyId = (filter != null) ? filter.getAgencyId() : null;
		
		VehicleCategory category = (filter != null)
				? ValidationUtils.parseEnum(VehicleCategory.class, filter.getCategory(), "Categoria inválida: " + filter.getCategory())
				: null;

		return vehicleBean.findByFilter(category, agencyId, VehicleStatus.AVAILABLE);
	}

	/**
	 * Lista todas as locações ativas de um cliente com veículo e agências carregados.
	 *
	 * @param customerId identificador do cliente
	 * @return lista de locações em andamento do cliente
	 * @throws NamingException se ocorrer erro no lookup JNDI
	 */
	@QueryMapping
	public List<Rental> activeRentalsByCustomer(@Argument Long customerId) throws NamingException {
		
		IRental rentalBean = EjbService.getRentalBean();
		
		return rentalBean.findActiveByUser(customerId);
	}

	/**
	 * Retorna os totais agregados da frota a partir do singleton em cache {@link IFleetStatus}.
	 *
	 * @return objeto {@link DashboardDTO} com as quantidades por status
	 * @throws NamingException se ocorrer erro no lookup JNDI
	 */
	@QueryMapping
	public DashboardDTO fleetDashboard() throws NamingException {
		
		IFleetStatus fleetStatus = EjbService.getFleetStatusBean();

		return new DashboardDTO(
				fleetStatus.getTotalVehicles().intValue(),
				fleetStatus.getTotalAvailable().intValue(),
				fleetStatus.getTotalRented().intValue(),
				fleetStatus.getTotalReserved().intValue(),
				fleetStatus.getTotalInMaintenance().intValue()
		);
	}

	/**
	 * Cadastra um novo veículo validando unicidade da placa e existência da agência.
	 *
	 * @param vehicle dados de entrada do veículo
	 * @return veículo cadastrado com status inicial {@code AVAILABLE}
	 * @throws NamingException se ocorrer erro no lookup JNDI
	 */
	@MutationMapping
	public Vehicle registerVehicle(@Argument VehicleInputDTO vehicle) throws NamingException {
		
		if (vehicle == null || ValidationUtils.isBlank(vehicle.getLicensePlate()) || ValidationUtils.isBlank(vehicle.getBrand())
				|| ValidationUtils.isBlank(vehicle.getModel()) || vehicle.getYear() == null
				|| ValidationUtils.isBlank(vehicle.getCategory()) || vehicle.getDailyPrice() == null
				|| vehicle.getAgencyId() == null) {
			throw new IllegalArgumentException("Todos os campos obrigatórios do veículo devem ser informados.");
		}

		IVehicle vehicleBean = EjbService.getVehicleBean();
		IAgency agencyBean = EjbService.getAgencyBean();
		IFleetStatus fleetStatus = EjbService.getFleetStatusBean();

		String plate = vehicle.getLicensePlate().trim();
		if (!vehicleBean.searchByField("licensePlate", plate).isEmpty())
			throw new IllegalStateException("Já existe um veículo cadastrado com a placa " + plate + ".");
		
		Agency agency = agencyBean.searchByPrimaryKey(vehicle.getAgencyId());
		if (agency == null) 
			throw new IllegalArgumentException("Agência não encontrada: " + vehicle.getAgencyId());

		Vehicle newVehicle = new Vehicle();
		
		newVehicle.setLicensePlate(plate);
		newVehicle.setBrand(vehicle.getBrand().trim());
		newVehicle.setModel(vehicle.getModel().trim());
		newVehicle.setYear(vehicle.getYear());
		newVehicle.setCategory(ValidationUtils.parseEnum(VehicleCategory.class, vehicle.getCategory(), "Categoria inválida: " + vehicle.getCategory()));
		newVehicle.setDailyPrice(vehicle.getDailyPrice());
		newVehicle.setStatus(VehicleStatus.AVAILABLE);
		newVehicle.setAgency(agency);

		Vehicle created = vehicleBean.create(newVehicle);
		
		fleetStatus.refreshCache();
		
		return created;
	}

	/**
	 * Altera o status de um veículo respeitando as regras de transição permitidas.
	 *
	 * @param vehicleId identificador do veículo
	 * @param status novo status desejado
	 * @return veículo atualizado
	 * @throws NamingException se ocorrer erro no lookup JNDI
	 */
	@MutationMapping
	public Vehicle updateVehicleStatus(@Argument Long vehicleId, @Argument String status) throws NamingException {
		
		if (ValidationUtils.isBlank(status)) 
			throw new IllegalArgumentException("Status deve ser informado.");
		
		IVehicle vehicleBean = EjbService.getVehicleBean();
		IFleetStatus fleetStatus = EjbService.getFleetStatusBean();

		Vehicle vehicle = vehicleBean.searchByPrimaryKey(vehicleId);
		if (vehicle == null) 
			throw new IllegalArgumentException("Veículo não encontrado: " + vehicleId);
		
		VehicleStatus newStatus = ValidationUtils.parseEnum(VehicleStatus.class, status, "Status de veículo inválido: " + status);
		
		if (vehicle.getStatus() == VehicleStatus.RENTED && newStatus != VehicleStatus.RENTED) 
			throw new IllegalStateException("Veículo alugado não pode ter o status alterado diretamente antes da devolução.");

		if (newStatus == VehicleStatus.RENTED && vehicle.getStatus() != VehicleStatus.RENTED) 
			throw new IllegalStateException("Não é possível alterar manualmente para RENTED sem registrar uma locação.");
		
		vehicle.setStatus(newStatus);
		Vehicle updated = vehicleBean.update(vehicle);
		
		fleetStatus.refreshCache();
		
		return updated;
	}
}