package br.autorent.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.naming.NamingException;

import br.autorent.dto.RentalDTO;
import br.autorent.dto.RentalRequestDTO;
import br.autorent.enums.RentalStatus;
import br.autorent.enums.VehicleStatus;
import br.autorent.exceptions.ApiException;
import br.autorent.model.Agency;
import br.autorent.model.Rental;
import br.autorent.model.User;
import br.autorent.model.Vehicle;
import br.autorent.sessionbeans.interfaces.IAgency;
import br.autorent.sessionbeans.interfaces.IFleetStatus;
import br.autorent.sessionbeans.interfaces.IRental;
import br.autorent.sessionbeans.interfaces.IRentalProcess;
import br.autorent.sessionbeans.interfaces.IUser;
import br.autorent.sessionbeans.interfaces.IVehicle;
import br.autorent.utils.ValidationUtils;
import jakarta.ws.rs.core.Response.Status;

/**
 * Camada de serviço REST para orquestração de locações, retiradas e devoluções.
 * Utiliza os EJBs {@link IRental}, {@link IRentalProcess}, {@link IVehicle}, {@link IAgency}, {@link IUser} e {@link IFleetStatus}.
 */
public class RentalService {

	private final IRental rentalBean;
	private final IVehicle vehicleBean;
	private final IAgency agencyBean;
	private final IUser userBean;
	private final IFleetStatus fleetStatusBean;

	/**
	 * Inicializa o serviço obtendo os beans remotos necessários para o fluxo de locação.
	 *
	 * @throws NamingException se ocorrer erro na localização dos EJBs
	 */
	public RentalService() throws NamingException {
		this.rentalBean = EjbService.getRentalBean();
		this.vehicleBean = EjbService.getVehicleBean();
		this.agencyBean = EjbService.getAgencyBean();
		this.userBean = EjbService.getUserBean();
		this.fleetStatusBean = EjbService.getFleetStatusBean();
	}

	/**
	 * Registra uma nova locação ou reserva por meio do EJB stateful {@link IRentalProcess}.
	 *
	 * @param dto dados da locação solicitada
	 * @return locação criada convertida em DTO
	 * @throws ApiException se dados faltarem (400), entidade não existir (404) ou veículo estiver indisponível (409)
	 */
	public RentalDTO createRental(RentalRequestDTO dto) {

		if (dto == null || dto.getUserId() == null || dto.getVehicleId() == null || dto.getPickupAgencyId() == null || dto.getReturnAgencyId() == null
			|| ValidationUtils.isBlank(dto.getExpectedReturnDate())) {

			throw new ApiException(Status.BAD_REQUEST, "Dados obrigatórios da locação não informados.");
		}

		User customer = userBean.searchByPrimaryKey(dto.getUserId());
		if (customer == null) 
			throw new ApiException(Status.NOT_FOUND, "Cliente não encontrado: " + dto.getUserId());

		Vehicle vehicle = vehicleBean.searchByPrimaryKey(dto.getVehicleId());
		if (vehicle == null) 
			throw new ApiException(Status.NOT_FOUND, "Veículo não encontrado: " + dto.getVehicleId());

		Agency pickupAgency = agencyBean.searchByPrimaryKey(dto.getPickupAgencyId());
		if (pickupAgency == null) 
			throw new ApiException(Status.NOT_FOUND, "Agência de retirada não encontrada: " + dto.getPickupAgencyId());

		Agency returnAgency = agencyBean.searchByPrimaryKey(dto.getReturnAgencyId());
		if (returnAgency == null) 
			throw new ApiException(Status.NOT_FOUND, "Agência de devolução não encontrada: " + dto.getReturnAgencyId());

		LocalDate pickupDate = ValidationUtils.parseDateOrDefault(dto.getPickupDate(), LocalDate.now());
		LocalDate expectedReturnDate = ValidationUtils.parseDate(dto.getExpectedReturnDate());

		if (vehicle.getStatus() != VehicleStatus.AVAILABLE) 
			throw new ApiException(Status.CONFLICT, "O veículo selecionado não está disponível para locação.");

		try {

			IRentalProcess rentalProcess = EjbService.createRentalProcessBean();

			rentalProcess.setCustomer(customer);
			rentalProcess.setVehicle(vehicle);
			rentalProcess.setPickupAgency(pickupAgency);
			rentalProcess.setReturnAgency(returnAgency);
			rentalProcess.setPeriod(pickupDate, expectedReturnDate);

			Rental created = Boolean.TRUE.equals(dto.getReservation())
					? rentalProcess.confirmReservation()
					: rentalProcess.confirmRental();

			return RentalDTO.fromEntity(created);

		} catch (IllegalStateException e) {
			throw new ApiException(Status.CONFLICT, e.getMessage());

		} catch (NamingException e) {
			throw new ApiException(Status.INTERNAL_SERVER_ERROR, "Erro ao acessar o serviço de locação.");
		}
	}

	/**
	 * Busca uma locação pelo identificador.
	 *
	 * @param id identificador da locação
	 * @return dados da locação encontrada
	 * @throws ApiException se a locação não existir (404)
	 */
	public RentalDTO findById(Long id) {

		Rental rental = rentalBean.searchByPrimaryKey(id);

		if (rental == null) 
			throw new ApiException(Status.NOT_FOUND, "Locação não encontrada: " + id);
		
		return RentalDTO.fromEntity(rental);
	}

	/**
	 * Lista todas as locações de um cliente.
	 *
	 * @param customerId identificador do cliente
	 * @return lista de locações do cliente
	 * @throws ApiException se o cliente não existir (404)
	 */
	public List<RentalDTO> findByCustomer(Long customerId) {

		User customer = userBean.searchByPrimaryKey(customerId);

		if (customer == null) 
			throw new ApiException(Status.NOT_FOUND, "Cliente não encontrado: " + customerId);
		
		List<RentalDTO> result = new ArrayList<>();
		for (Rental rental : rentalBean.findByUser(customerId)) 
			result.add(RentalDTO.fromEntity(rental));
		
		return result;
	}

	/**
	 * Registra a retirada de um veículo a partir de uma reserva pendente.
	 * Atualiza a locação para {@code IN_PROGRESS} e o veículo para {@code RENTED}.
	 *
	 * @param id identificador da locação
	 * @return locação atualizada
	 * @throws ApiException se locação não existir (404) ou não permitir retirada (409)
	 */
	public RentalDTO registerPickup(Long id) {

		Rental rental = rentalBean.searchByPrimaryKey(id);

		if (rental == null) 
			throw new ApiException(Status.NOT_FOUND, "Locação não encontrada: " + id);
		
		if (rental.getStatus() != RentalStatus.RESERVED) 
			throw new ApiException(Status.CONFLICT, "A locação não está em situação que permita retirada.");
		
		Vehicle vehicle = rental.getVehicle();
		if (vehicle == null || vehicle.getStatus() == VehicleStatus.RENTED) 
			throw new ApiException(Status.CONFLICT, "Veículo já se encontra alugado.");

		rental.setStatus(RentalStatus.IN_PROGRESS);
		rental.setPickupDate(LocalDate.now());

		Rental updatedRental = rentalBean.update(rental);

		vehicle.setStatus(VehicleStatus.RENTED);
		vehicleBean.update(vehicle);
		fleetStatusBean.refreshCache();

		return RentalDTO.fromEntity(updatedRental);
	}

	/**
	 * Registra a devolução de um veículo de uma locação ativa.
	 * Atualiza a locação para {@code COMPLETED}, o veículo para {@code AVAILABLE} e sua agência atual.
	 *
	 * @param id identificador da locação
	 * @param returnAgencyId identificador da agência onde o veículo foi devolvido (opcional se já prevista)
	 * @return locação atualizada
	 * @throws ApiException se agência não for informada (400), entidade não existir (404) ou locação não estiver ativa (409)
	 */
	public RentalDTO registerReturn(Long id, Long returnAgencyId) {

		Rental rental = rentalBean.searchByPrimaryKey(id);

		if (rental == null) 
			throw new ApiException(Status.NOT_FOUND, "Locação não encontrada: " + id);
		
		if (rental.getStatus() != RentalStatus.IN_PROGRESS && rental.getStatus() != RentalStatus.OVERDUE) 
			throw new ApiException(Status.CONFLICT, "A locação não está ativa para devolução.");

		Agency returnAgency;

		if (returnAgencyId != null) {
			returnAgency = agencyBean.searchByPrimaryKey(returnAgencyId);

			if (returnAgency == null) 
				throw new ApiException(Status.NOT_FOUND, "Agência de devolução não encontrada: " + returnAgencyId);
			
		} else {
			returnAgency = rental.getReturnAgency();

			if (returnAgency == null) 
				throw new ApiException(Status.BAD_REQUEST, "Agência de devolução deve ser informada.");
		}

		rental.setStatus(RentalStatus.COMPLETED);
		rental.setReturnDate(LocalDate.now());
		rental.setReturnAgency(returnAgency);

		Rental updatedRental = rentalBean.update(rental);

		Vehicle vehicle = rental.getVehicle();
		vehicle.setStatus(VehicleStatus.AVAILABLE);
		vehicle.setAgency(returnAgency);
		vehicleBean.update(vehicle);
		fleetStatusBean.refreshCache();

		return RentalDTO.fromEntity(updatedRental);
	}
}