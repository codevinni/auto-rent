package autorent.AutoRentGraphQL.exceptions;

import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.web.bind.annotation.ControllerAdvice;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;

/**
 * Mapeador global que converte exceções de validação e negócio em erros GraphQL adequados.
 */
@ControllerAdvice
public class GraphQlExceptionMapper {

	/**
	 * Mapeia erros de validação de entrada e regras de negócio para {@link ErrorType#BAD_REQUEST}.
	 *
	 * @param exception exceção lançada pelo controller
	 * @param env ambiente de execução da consulta GraphQL
	 * @return erro GraphQL formatado com a mensagem da exceção
	 */
	@GraphQlExceptionHandler({ IllegalArgumentException.class, IllegalStateException.class })
	public GraphQLError toGraphQlError(RuntimeException exception, DataFetchingEnvironment env) {
		return GraphqlErrorBuilder.newError(env).errorType(ErrorType.BAD_REQUEST)
				.message(exception.getMessage()).build();
	}
}