package br.edu.utfpr.matriculas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Classe principal da aplicação.
 *
 * Fluxo: POST /matriculas -> exchange matricula.direct -> fila de solicitações
 * -> consumidor valida -> exchange -> fila de resultado -> consumidor exibe no console.
 */
@SpringBootApplication
@ConfigurationPropertiesScan // registra o record RabbitProperties (prefixo "app.rabbitmq")
public class MatriculasApplication {

	public static void main(String[] args) {
		SpringApplication.run(MatriculasApplication.class, args);
	}
}
