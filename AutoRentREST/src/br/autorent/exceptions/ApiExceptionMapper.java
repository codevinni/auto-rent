package br.autorent.exceptions;

import java.util.Map;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Mapeador JAX-RS que converte {@link ApiException} em respostas HTTP JSON adequadas.
 */
@Provider
public class ApiExceptionMapper implements ExceptionMapper<ApiException> {

	/**
	 * Constrói a resposta HTTP com o status e a mensagem da exceção.
	 *
	 * @param exception exceção lançada pela camada de serviço
	 * @return resposta HTTP JSON com o código de erro correspondente
	 */
	@Override
	public Response toResponse(ApiException exception) {
		return Response.status(exception.getStatus()).type(MediaType.APPLICATION_JSON)
				.entity(Map.of("error", exception.getMessage())).build();
	}
}