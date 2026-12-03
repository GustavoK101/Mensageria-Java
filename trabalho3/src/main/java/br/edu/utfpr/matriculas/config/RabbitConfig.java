package br.edu.utfpr.matriculas.config;

import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração do RabbitMQ.
 *
 * A exchange e as filas JÁ EXISTEM na instância CloudAMQP do professor, então
 * aqui não declaramos nada: apenas configuramos a conversão das mensagens para JSON.
 * (Para testar com um RabbitMQ local, veja {@link RabbitLocalConfig}.)
 */
@Configuration
public class RabbitConfig {

	/**
	 * Conversor que serializa/deserializa os DTOs em JSON.
	 * O Spring Boot aplica este bean automaticamente ao RabbitTemplate (envio)
	 * e aos @RabbitListener (recebimento).
	 */
	@Bean
	public MessageConverter jsonMessageConverter() {
		return new JacksonJsonMessageConverter();
	}
}
