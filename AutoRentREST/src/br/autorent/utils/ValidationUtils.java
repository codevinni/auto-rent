package br.autorent.utils;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import br.autorent.exceptions.ApiException;
import jakarta.ws.rs.core.Response.Status;

/**
 * Utilitário para validação e conversão de parâmetros de entrada da API REST.
 */
public class ValidationUtils {

	/**
	 * Verifica se uma string é nula ou contém apenas espaços em branco.
	 *
	 * @param value texto a verificar
	 * @return {@code true} se nulo ou vazio
	 */
	public static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}

	/**
	 * Converte um valor em texto para o enum informado, retornando {@code null} se vazio.
	 *
	 * @param enumType classe do enum de destino
	 * @param value texto a converter
	 * @param errorMessage mensagem de erro caso o valor seja inválido
	 * @param <E> tipo do enum
	 * @return constante do enum correspondente ou {@code null}
	 * @throws ApiException se o texto não corresponder a nenhuma constante válida (400)
	 */
	public static <E extends Enum<E>> E parseEnum(Class<E> enumType, String value, String errorMessage) {

		if (isBlank(value)) 
			return null;

		try {
			return Enum.valueOf(enumType, value.trim().toUpperCase());
		} catch (IllegalArgumentException e) {
			throw new ApiException(Status.BAD_REQUEST, errorMessage);
		}
	}

	/**
	 * Converte uma string no formato {@code YYYY-MM-DD} em {@link LocalDate}.
	 *
	 * @param date data em texto
	 * @return objeto {@link LocalDate} correspondente
	 * @throws ApiException se o formato da data for inválido (400)
	 */
	public static LocalDate parseDate(String date) {
		try {
			return LocalDate.parse(date.trim());
		} catch (DateTimeParseException e) {
			throw new ApiException(Status.BAD_REQUEST, "Data inválida (use YYYY-MM-DD): " + date);
		}
	}

	/**
	 * Converte uma string de data em {@link LocalDate} ou retorna o valor padrão se vazia.
	 *
	 * @param date data em texto
	 * @param defaultValue valor padrão caso {@code date} seja nulo ou vazio
	 * @return objeto {@link LocalDate} resultante
	 */
	public static LocalDate parseDateOrDefault(String date, LocalDate defaultValue) {

		if (isBlank(date)) 
			return defaultValue;

		return parseDate(date);
	}
}
