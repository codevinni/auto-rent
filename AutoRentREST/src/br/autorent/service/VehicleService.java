package br.autorent.service;

import java.util.ArrayList;
import java.util.List;

import javax.naming.NamingException;

import br.autorent.dto.VehicleDTO;
import br.autorent.enums.VehicleCategory;
import br.autorent.enums.VehicleStatus;
import br.autorent.exceptions.ApiException;
import br.autorent.model.Agency;
import br.autorent.model.Vehicle;
import br.autorent.sessionbeans.interfaces.IAgency;
import br.autorent.sessionbeans.interfaces.IFleetStatus;
import br.autorent.sessionbeans.interfaces.IVehicle;
import br.autorent.utils.ValidationUtils;
import jakarta.ws.rs.core.Response.Status;

/**
 * Camada de serviço REST para operações e orquestração de veículos via EJBs.
 * Valida regras de unicidade de placa, transição de status e importação XML/JSON.
 */
public class VehicleService {

	private final IVehicle vehicleBean;
	private final IAgency agencyBean;
	private final IFleetStatus fleetStatusBean;

	/**
	 * Inicializa o serviço obtendo os beans remotos de veículos, agências e frota.
	 *
	 * @throws NamingException se ocorrer erro na localização dos EJBs
	 */
	public VehicleService() throws NamingException {
		this.vehicleBean = EjbService.getVehicleBean();
		this.agencyBean = EjbService.getAgencyBean();
		this.fleetStatusBean = EjbService.getFleetStatusBean();
	}

	/**
	 * Cadastra um novo veículo com status inicial {@code AVAILABLE}.
	 *
	 * @param licensePlate placa do veículo
	 * @param brand marca do veículo
	 * @param model modelo do veículo
	 * @param year ano de fabricação
	 * @param category categoria do veículo em texto
	 * @param dailyPrice valor da diária
	 * @param agencyId identificador da agência vinculada
	 * @return veículo cadastrado convertido em DTO
	 * @throws ApiException se campos obrigatórios faltarem (400), agência não existir (404) ou placa já existir (409)
	 */
	public VehicleDTO createVehicle(String licensePlate, String brand, String model, Integer year,
			String category, Double dailyPrice, Long agencyId) {

		if (ValidationUtils.isBlank(licensePlate) || ValidationUtils.isBlank(brand) || ValidationUtils.isBlank(model) || year == null
				|| ValidationUtils.isBlank(category) || dailyPrice == null || agencyId == null) {
			throw new ApiException(Status.BAD_REQUEST, "Todos os campos obrigatórios do veículo devem ser informados.");
		}

		String plate = licensePlate.trim();
		if (!vehicleBean.searchByField("licensePlate", plate).isEmpty()) 
			throw new ApiException(Status.CONFLICT, "Já existe um veículo cadastrado com a placa " + plate + ".");

		Agency agency = agencyBean.searchByPrimaryKey(agencyId);
		if (agency == null) 
			throw new ApiException(Status.NOT_FOUND, "Agência não encontrada: " + agencyId);
		
		VehicleCategory categoryEnum = ValidationUtils.parseEnum(VehicleCategory.class, category, "Categoria inválida: " + category);

		Vehicle vehicle = new Vehicle();

		vehicle.setLicensePlate(plate);
		vehicle.setBrand(brand.trim());
		vehicle.setModel(model.trim());
		vehicle.setYear(year);
		vehicle.setCategory(categoryEnum);
		vehicle.setDailyPrice(dailyPrice);
		vehicle.setStatus(VehicleStatus.AVAILABLE);
		vehicle.setAgency(agency);

		Vehicle created = vehicleBean.create(vehicle);
		fleetStatusBean.refreshCache();

		return VehicleDTO.fromEntity(created);
	}

	/**
	 * Busca um veículo pelo identificador.
	 *
	 * @param id identificador do veículo
	 * @return dados do veículo encontrado
	 * @throws ApiException se o veículo não existir (404)
	 */
	public VehicleDTO findById(Long id) {

		Vehicle vehicle = vehicleBean.searchByPrimaryKey(id);

		if (vehicle == null) 
			throw new ApiException(Status.NOT_FOUND, "Veículo não encontrado: " + id);

		return VehicleDTO.fromEntity(vehicle);
	}

	/**
	 * Atualiza os dados de um veículo existente, respeitando unicidade de placa e transição de status.
	 *
	 * @param id identificador do veículo
	 * @param dto dados atualizados do veículo
	 * @return veículo atualizado convertido em DTO
	 * @throws ApiException se dados forem inválidos (400), veículo/agência não existir (404) ou houver conflito de placa/status (409)
	 */
	public VehicleDTO updateVehicle(Long id, VehicleDTO dto) {

		if (dto == null) 
			throw new ApiException(Status.BAD_REQUEST, "Dados do veículo não informados.");

		Vehicle vehicle = vehicleBean.searchByPrimaryKey(id);
		if (vehicle == null) 
			throw new ApiException(Status.NOT_FOUND, "Veículo não encontrado: " + id);
		
		if (!ValidationUtils.isBlank(dto.getLicensePlate())) {

			String newPlate = dto.getLicensePlate().trim();

			if (!newPlate.equalsIgnoreCase(vehicle.getLicensePlate())
					&& !vehicleBean.searchByField("licensePlate", newPlate).isEmpty()) {
				throw new ApiException(Status.CONFLICT, "Já existe outro veículo com a placa " + newPlate + ".");
			}

			vehicle.setLicensePlate(newPlate);
		}

		if (!ValidationUtils.isBlank(dto.getBrand())) 
			vehicle.setBrand(dto.getBrand().trim());
		
		if (!ValidationUtils.isBlank(dto.getModel())) 
			vehicle.setModel(dto.getModel().trim());
		
		if (dto.getYear() != null) 
			vehicle.setYear(dto.getYear());
		
		if (dto.getCategory() != null) 
			vehicle.setCategory(dto.getCategory());
		
		if (dto.getDailyPrice() != null) 
			vehicle.setDailyPrice(dto.getDailyPrice());
		
		if (dto.getAgencyId() != null) {

			Agency agency = agencyBean.searchByPrimaryKey(dto.getAgencyId());

			if (agency == null) 
				throw new ApiException(Status.NOT_FOUND, "Agência não encontrada: " + dto.getAgencyId());
			
			vehicle.setAgency(agency);
		}
		
		if (dto.getStatus() != null) {

			if (vehicle.getStatus() == VehicleStatus.RENTED && dto.getStatus() != VehicleStatus.RENTED) 
				throw new ApiException(Status.CONFLICT, "Veículo alugado não pode ser disponibilizado diretamente antes da devolução.");
			
			vehicle.setStatus(dto.getStatus());
		}

		Vehicle updated = vehicleBean.update(vehicle);
		fleetStatusBean.refreshCache();

		return VehicleDTO.fromEntity(updated);
	}

	/**
	 * Lista veículos aplicando filtros opcionais de agência, categoria e status.
	 *
	 * @param agencyId identificador da agência (opcional)
	 * @param category categoria do veículo em texto (opcional)
	 * @param status status do veículo em texto (opcional)
	 * @return lista de veículos encontrados
	 * @throws ApiException se algum filtro de enum for inválido (400)
	 */
	public List<VehicleDTO> listVehicles(Long agencyId, String category, String status) {

		VehicleCategory categoryEnum = ValidationUtils.parseEnum(VehicleCategory.class, category, "Categoria inválida: " + category);
		VehicleStatus statusEnum = ValidationUtils.parseEnum(VehicleStatus.class, status, "Status de veículo inválido: " + status);

		List<Vehicle> vehicles = vehicleBean.findByFilter(categoryEnum, agencyId, statusEnum);
		List<VehicleDTO> result = new ArrayList<>();

		for (Vehicle vehicle : vehicles) 
			result.add(VehicleDTO.fromEntity(vehicle));
		
		return result;
	}

	/**
	 * Importa veículos recebidos via XML ou JSON sem duplicar placas existentes.
	 * Novos veículos são criados como {@code AVAILABLE} e veículos existentes têm sua agência atualizada.
	 *
	 * @param importedVehicles lista de veículos recebidos na importação
	 * @return lista de veículos cadastrados ou atualizados
	 * @throws ApiException se dados obrigatórios faltarem (400), agência não existir (404) ou houver conflito de transferência (409)
	 */
	public List<VehicleDTO> importVehicles(List<VehicleDTO> importedVehicles) {

		if (importedVehicles == null || importedVehicles.isEmpty()) 
			throw new ApiException(Status.BAD_REQUEST, "Lista de veículos para importação está vazia.");
		
		List<VehicleDTO> processed = new ArrayList<>();

		for (VehicleDTO item : importedVehicles) {

			if (item == null || ValidationUtils.isBlank(item.getLicensePlate()) || item.getAgencyId() == null) 
				throw new ApiException(Status.BAD_REQUEST, "licensePlate e agencyId são obrigatórios na importação.");
			
			String plate = item.getLicensePlate().trim();
			Agency agency = agencyBean.searchByPrimaryKey(item.getAgencyId());
			if (agency == null) 
				throw new ApiException(Status.NOT_FOUND, "Agência informada não existe: " + item.getAgencyId());
			
			List<Vehicle> existingList = vehicleBean.searchByField("licensePlate", plate);

			if (!existingList.isEmpty()) {

				Vehicle existing = existingList.get(0);

				if (existing.getStatus() == VehicleStatus.RENTED && (existing.getAgency() == null || !existing.getAgency().getId().equals(agency.getId()))) 
					throw new ApiException(Status.CONFLICT, "Veículo de placa " + plate + " está alugado e não pode ser transferido de agência.");
				
				existing.setAgency(agency);

				Vehicle updated = vehicleBean.update(existing);
				processed.add(VehicleDTO.fromEntity(updated));

			} else {

				if (ValidationUtils.isBlank(item.getBrand()) || ValidationUtils.isBlank(item.getModel()) || item.getYear() == null
						|| item.getCategory() == null || item.getDailyPrice() == null) {
					throw new ApiException(Status.BAD_REQUEST, "Campos obrigatórios ausentes para o novo veículo de placa " + plate + ".");
				}

				Vehicle newVehicle = new Vehicle();

				newVehicle.setLicensePlate(plate);
				newVehicle.setBrand(item.getBrand().trim());
				newVehicle.setModel(item.getModel().trim());
				newVehicle.setYear(item.getYear());
				newVehicle.setCategory(item.getCategory());
				newVehicle.setDailyPrice(item.getDailyPrice());
				newVehicle.setStatus(VehicleStatus.AVAILABLE);
				newVehicle.setAgency(agency);

				Vehicle created = vehicleBean.create(newVehicle);
				processed.add(VehicleDTO.fromEntity(created));
			}
		}

		fleetStatusBean.refreshCache();
		return processed;
	}
}