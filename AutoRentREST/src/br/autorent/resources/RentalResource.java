package br.autorent.resources;

import javax.naming.NamingException;

import br.autorent.dto.RentalDTO;
import br.autorent.dto.RentalRequestDTO;
import br.autorent.service.RentalService;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Resource JAX-RS para registro e acompanhamento de locações.
 */
@Path("/locacoes")
@Produces(MediaType.APPLICATION_JSON)
public class RentalResource {

	private final RentalService rentalService;

	/**
	 * Inicializa o resource instanciando o serviço de locações.
	 *
	 * @throws NamingException se ocorrer erro na localização dos EJBs
	 */
	public RentalResource() throws NamingException {
		this.rentalService = new RentalService();
	}

	/**
	 * Registra uma nova locação ou reserva.
	 *
	 * @param dto dados da locação solicitada
	 * @return resposta HTTP 201 com a locação criada
	 */
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	public Response createRental(RentalRequestDTO dto) {
		RentalDTO created = rentalService.createRental(dto);
		return Response.status(Status.CREATED).entity(created).build();
	}

	/**
	 * Busca uma locação pelo identificador.
	 *
	 * @param id identificador da locação
	 * @return resposta HTTP 200 com os dados da locação
	 */
	@GET
	@Path("/{id}")
	public Response findById(@PathParam("id") Long id) {
		RentalDTO rental = rentalService.findById(id);
		return Response.ok(rental).build();
	}

	/**
	 * Registra a retirada do veículo referente a uma reserva.
	 *
	 * @param id identificador da locação
	 * @return resposta HTTP 200 com a locação atualizada
	 */
	@PATCH
	@Path("/{id}/retirada")
	public Response registerPickup(@PathParam("id") Long id) {
		RentalDTO updated = rentalService.registerPickup(id);
		return Response.ok(updated).build();
	}

	/**
	 * Registra a devolução do veículo de uma locação ativa.
	 *
	 * @param id identificador da locação
	 * @param returnAgencyId identificador da agência de devolução (opcional)
	 * @return resposta HTTP 200 com a locação atualizada
	 */
	@PATCH
	@Path("/{id}/devolucao")
	public Response registerReturn(
			@PathParam("id") Long id,
			@QueryParam("returnAgencyId") Long returnAgencyId) {

		RentalDTO updated = rentalService.registerReturn(id, returnAgencyId);
		return Response.ok(updated).build();
	}
}
