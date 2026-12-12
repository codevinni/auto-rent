package autorent.AutoRentGraphQL;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal que inicializa a aplicação Spring Boot GraphQL do AutoRent.
 */
@SpringBootApplication
public class AutoRentGraphQlApplication {

	/**
	 * Inicia o servidor HTTP na porta 8989 expondo o endpoint GraphQL e o GraphiQL.
	 *
	 * @param args argumentos de linha de comando
	 */
	public static void main(String[] args) {
		SpringApplication.run(AutoRentGraphQlApplication.class, args);
	}
}
