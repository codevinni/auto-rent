package br.autorent.resources;

import java.util.List;

import javax.naming.NamingException;

import br.autorent.dto.RentalDTO;
import br.autorent.service.RentalService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Resource JAX-RS para consulta das locações de um cliente.
 */
@Path("/clientes")
@Produces(MediaType.APPLICATION_JSON)
public class CustomerResource {

	private final RentalService rentalService;

	/**
	 * Inicializa o resource instanciando o serviço de locações.
	 *
	 * @throws NamingException se ocorrer erro na localização dos EJBs
	 */
	public CustomerResource() throws NamingException {
		this.rentalService = new RentalService();
	}

	/**
	 * Lista todas as locações de um determinado cliente.
	 *
	 * @param id identificador do cliente
	 * @return resposta HTTP 200 com as locações do cliente
	 */
	@GET
	@Path("/{id}/locacoes")
	public Response listRentalsByCustomer(@PathParam("id") Long id) {
		List<RentalDTO> rentals = rentalService.findByCustomer(id);
		return Response.ok(rentals).build();
	}
}
