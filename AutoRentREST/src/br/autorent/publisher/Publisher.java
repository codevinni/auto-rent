package br.autorent.publisher;

import java.net.URI;

import org.glassfish.jersey.jdkhttp.JdkHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import com.sun.net.httpserver.HttpServer;

/**
 * Classe principal que publica a API REST do AutoRent via Jersey e JDK HttpServer.
 */
public class Publisher {

	/**
	 * Inicia o servidor HTTP na porta 8888 expondo os recursos JAX-RS.
	 *
	 * @param args argumentos de linha de comando
	 */
	public static void main(String[] args) {

		ResourceConfig config = new ResourceConfig().packages("br.autorent.resources", "br.autorent.exceptions");

		HttpServer httpServer = JdkHttpServerFactory.createHttpServer(
				URI.create("http://localhost:8888/"), config);

		System.out.println("AutoRent REST API rodando em http://localhost:8888/");
	}
}
