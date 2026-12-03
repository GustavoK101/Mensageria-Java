package br.edu.utfpr.matriculas.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Usada SOMENTE com o profile "local" (RabbitMQ rodando na própria máquina).
 *
 * No CloudAMQP do professor a exchange, as filas e os bindings já estão criados.
 * Num RabbitMQ local eles não existem, então esta classe os declara com os mesmos
 * nomes, para que o fluxo possa ser testado sem a instância compartilhada.
 *
 * Ativar com: ./mvnw spring-boot:run -Dspring-boot.run.profiles=local
 */
@Configuration
@Profile("local")
public class RabbitLocalConfig {

	@Bean
	public DirectExchange matriculaExchange(RabbitProperties props) {
		return new DirectExchange(props.exchange());
	}

	@Bean
	public Queue filaSolicitacoes(RabbitProperties props) {
		return new Queue(props.filaSolicitacoes());
	}

	@Bean
	public Queue filaResultado(RabbitProperties props) {
		return new Queue(props.filaResultado());
	}

	/** Liga a fila de solicitações à exchange pela routing key "RA.solicitadas". */
	@Bean
	public Binding bindingSolicitacoes(Queue filaSolicitacoes, DirectExchange matriculaExchange, RabbitProperties props) {
		return BindingBuilder.bind(filaSolicitacoes).to(matriculaExchange).with(props.routingKeySolicitacoes());
	}

	/** Liga a fila de resultado à exchange pela routing key "RA.resultado". */
	@Bean
	public Binding bindingResultado(Queue filaResultado, DirectExchange matriculaExchange, RabbitProperties props) {
		return BindingBuilder.bind(filaResultado).to(matriculaExchange).with(props.routingKeyResultado());
	}
}
