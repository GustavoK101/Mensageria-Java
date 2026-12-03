package br.edu.utfpr.matriculas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Lê do application.yml (prefixo "app.rabbitmq") os nomes da exchange,
 * das filas e das routing keys do aluno, para não deixá-los fixos no código.
 */
@ConfigurationProperties(prefix = "app.rabbitmq")
public record RabbitProperties(
		String ra,
		String exchange,
		String filaSolicitacoes,
		String filaResultado,
		String routingKeySolicitacoes,
		String routingKeyResultado) {
}
