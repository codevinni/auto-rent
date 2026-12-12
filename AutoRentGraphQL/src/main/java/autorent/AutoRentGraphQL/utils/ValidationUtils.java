package autorent.AutoRentGraphQL.utils;

/**
 * Utilitário para validação e conversão de parâmetros de entrada da API GraphQL.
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
	 * @throws IllegalArgumentException se o texto não corresponder a nenhuma constante válida
	 */
	public static <E extends Enum<E>> E parseEnum(Class<E> enumType, String value, String errorMessage) {
		
		if (isBlank(value)) 
			return null;
		
		try {
			return Enum.valueOf(enumType, value.trim().toUpperCase());
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException(errorMessage);
		}
	}
}
