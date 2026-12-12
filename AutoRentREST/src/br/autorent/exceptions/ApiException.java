package br.autorent.exceptions;

import jakarta.ws.rs.core.Response.Status;

/**
 * Exceção de negócio e validação da camada REST, associada a um status HTTP.
 */
public class ApiException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private final Status status;

	/**
	 * Cria uma exceção REST com o status HTTP e a mensagem informados.
	 *
	 * @param status código de status HTTP correspondente ao erro
	 * @param message mensagem descritiva do erro
	 */
	public ApiException(Status status, String message) {
		super(message);
		this.status = status;
	}

	/** @return código de status HTTP associado à exceção */
	public Status getStatus() {
		return status;
	}
}
