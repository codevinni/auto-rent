package br.autorent.service;

import java.util.ArrayList;
import java.util.List;

import javax.naming.NamingException;

import br.autorent.dto.AgencyDTO;
import br.autorent.dto.VehicleDTO;
import br.autorent.enums.VehicleCategory;
import br.autorent.enums.VehicleStatus;
import br.autorent.exceptions.ApiException;
import br.autorent.model.Agency;
import br.autorent.model.Vehicle;
import br.autorent.sessionbeans.interfaces.IAgency;
import br.autorent.sessionbeans.interfaces.IVehicle;
import br.autorent.utils.ValidationUtils;
import jakarta.ws.rs.core.Response.Status;

/**
 * Camada de serviço REST para consulta de agências e veículos por unidade.
 * Orquestra as chamadas aos EJBs {@link IAgency} e {@link IVehicle}.
 */
public class AgencyService {

	private final IAgency agencyBean;
	private final IVehicle vehicleBean;

	/**
	 * Inicializa o serviço obtendo os beans remotos de agências e veículos.
	 *
	 * @throws NamingException se ocorrer erro na localização dos EJBs
	 */
	public AgencyService() throws NamingException {
		this.agencyBean = EjbService.getAgencyBean();
		this.vehicleBean = EjbService.getVehicleBean();
	}

	/**
	 * Lista todas as agências cadastradas.
	 *
	 * @return lista de agências convertidas em DTO
	 */
	public List<AgencyDTO> listAll() {

		List<AgencyDTO> result = new ArrayList<>();

		for (Agency agency : agencyBean.listAll()) 
			result.add(AgencyDTO.fromEntity(agency));
		
		return result;
	}

	/**
	 * Busca uma agência pelo identificador.
	 *
	 * @param id identificador da agência
	 * @return dados da agência encontrada
	 * @throws ApiException se a agência não existir (404)
	 */
	public AgencyDTO findById(Long id) {

		Agency agency = agencyBean.searchByPrimaryKey(id);

		if (agency == null) 
			throw new ApiException(Status.NOT_FOUND, "Agência não encontrada: " + id);
		
		return AgencyDTO.fromEntity(agency);
	}

	/**
	 * Lista os veículos de uma agência com filtros opcionais de status e categoria.
	 *
	 * @param agencyId identificador da agência
	 * @param status status do veículo em texto (opcional)
	 * @param category categoria do veículo em texto (opcional)
	 * @return lista de veículos da agência que atendem aos filtros
	 * @throws ApiException se a agência não existir (404) ou algum filtro for inválido (400)
	 */
	public List<VehicleDTO> listVehiclesByAgency(Long agencyId, String status, String category) {

		Agency agency = agencyBean.searchByPrimaryKey(agencyId);

		if (agency == null) 
			throw new ApiException(Status.NOT_FOUND, "Agência não encontrada: " + agencyId);

		VehicleStatus statusEnum = ValidationUtils.parseEnum(VehicleStatus.class, status, "Status de veículo inválido: " + status);
		VehicleCategory categoryEnum = ValidationUtils.parseEnum(VehicleCategory.class, category, "Categoria inválida: " + category);

		List<VehicleDTO> result = new ArrayList<>();
		
		for (Vehicle vehicle : vehicleBean.findByFilter(categoryEnum, agencyId, statusEnum)) 
			result.add(VehicleDTO.fromEntity(vehicle));
		
		return result;
	}
}