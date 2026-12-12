package br.autorent.resources;

import java.util.List;

import javax.naming.NamingException;

import br.autorent.dto.VehicleDTO;
import br.autorent.service.VehicleService;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Resource JAX-RS para gerenciamento de veículos e importação XML/JSON.
 */
@Path("/veiculos")
@Produces(MediaType.APPLICATION_JSON)
public class VehicleResource {

	private final VehicleService vehicleService;

	/**
	 * Inicializa o resource instanciando o serviço de veículos.
	 *
	 * @throws NamingException se ocorrer erro na localização dos EJBs
	 */
	public VehicleResource() throws NamingException {
		this.vehicleService = new VehicleService();
	}

	/**
	 * Cadastra um novo veículo a partir de formulário HTML.
	 *
	 * @param licensePlate placa do veículo
	 * @param brand marca do veículo
	 * @param model modelo do veículo
	 * @param year ano de fabricação
	 * @param category categoria do veículo
	 * @param dailyPrice valor da diária
	 * @param agencyId identificador da agência
	 * @return resposta HTTP 201 com o veículo cadastrado
	 */
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	public Response createVehicle(
			@FormParam("licensePlate") String licensePlate,
			@FormParam("brand") String brand,
			@FormParam("model") String model,
			@FormParam("year") Integer year,
			@FormParam("category") String category,
			@FormParam("dailyPrice") Double dailyPrice,
			@FormParam("agencyId") Long agencyId) {

		VehicleDTO created = vehicleService.createVehicle(licensePlate, brand, model, year, category, dailyPrice, agencyId);
		return Response.status(Status.CREATED).entity(created).build();
	}

	/**
	 * Busca um veículo pelo identificador.
	 *
	 * @param id identificador do veículo
	 * @return resposta HTTP 200 com os dados do veículo
	 */
	@GET
	@Path("/{id}")
	public Response findById(@PathParam("id") Long id) {
		VehicleDTO vehicle = vehicleService.findById(id);
		return Response.ok(vehicle).build();
	}

	/**
	 * Atualiza os dados de um veículo existente.
	 *
	 * @param id identificador do veículo
	 * @param dto dados atualizados do veículo
	 * @return resposta HTTP 200 com o veículo atualizado
	 */
	@PUT
	@Path("/{id}")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response updateVehicle(@PathParam("id") Long id, VehicleDTO dto) {
		VehicleDTO updated = vehicleService.updateVehicle(id, dto);
		return Response.ok(updated).build();
	}

	/**
	 * Lista veículos com filtros opcionais de agência, categoria e status.
	 *
	 * @param agencyId identificador da agência (opcional)
	 * @param category categoria do veículo (opcional)
	 * @param status status do veículo (opcional)
	 * @return resposta HTTP 200 com a lista de veículos
	 */
	@GET
	public Response listVehicles(
			@QueryParam("agencyId") Long agencyId,
			@QueryParam("category") String category,
			@QueryParam("status") String status) {

		List<VehicleDTO> vehicles = vehicleService.listVehicles(agencyId, category, status);
		return Response.ok(vehicles).build();
	}

	/**
	 * Importa uma lista de veículos em formato JSON ou XML sem duplicar placas existentes.
	 *
	 * @param importedVehicles lista de veículos recebida na requisição
	 * @return resposta HTTP 200 com os veículos processados
	 */
	@POST
	@Path("/importar")
	@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
	public Response importVehicles(List<VehicleDTO> importedVehicles) {
		List<VehicleDTO> result = vehicleService.importVehicles(importedVehicles);
		return Response.ok(result).build();
	}
}
