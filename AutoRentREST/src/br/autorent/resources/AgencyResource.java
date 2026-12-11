package br.autorent.resources;

import java.util.List;

import javax.naming.NamingException;

import br.autorent.dto.AgencyDTO;
import br.autorent.dto.VehicleDTO;
import br.autorent.service.AgencyService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Resource JAX-RS para consulta de agências e seus veículos.
 */
@Path("/agencias")
@Produces(MediaType.APPLICATION_JSON)
public class AgencyResource {

	private final AgencyService agencyService;

	/**
	 * Inicializa o resource instanciando o serviço de agências.
	 *
	 * @throws NamingException se ocorrer erro na localização dos EJBs
	 */
	public AgencyResource() throws NamingException {
		this.agencyService = new AgencyService();
	}

	/**
	 * Lista todas as agências cadastradas.
	 *
	 * @return resposta HTTP 200 com a lista de agências
	 */
	@GET
	public Response listAgencies() {
		List<AgencyDTO> agencies = agencyService.listAll();
		return Response.ok(agencies).build();
	}

	/**
	 * Busca uma agência pelo identificador.
	 *
	 * @param id identificador da agência
	 * @return resposta HTTP 200 com os dados da agência
	 */
	@GET
	@Path("/{id}")
	public Response findById(@PathParam("id") Long id) {
		AgencyDTO agency = agencyService.findById(id);
		return Response.ok(agency).build();
	}

	/**
	 * Lista os veículos de uma agência com filtros opcionais de status e categoria.
	 *
	 * @param id identificador da agência
	 * @param status status do veículo (opcional)
	 * @param category categoria do veículo (opcional)
	 * @return resposta HTTP 200 com os veículos da agência
	 */
	@GET
	@Path("/{id}/veiculos")
	public Response listVehiclesByAgency(
			@PathParam("id") Long id,
			@QueryParam("status") String status,
			@QueryParam("category") String category) {

		List<VehicleDTO> vehicles = agencyService.listVehiclesByAgency(id, status, category);
		return Response.ok(vehicles).build();
	}
}
