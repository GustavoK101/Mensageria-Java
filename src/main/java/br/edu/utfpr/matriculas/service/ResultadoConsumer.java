package br.edu.utfpr.matriculas.service;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import br.edu.utfpr.matriculas.dto.ResultadoMatricula;

/**
 * Consumidor da fila de resultado ("aluno.RA.matriculas.resultado").
 * Exibe no console o resultado final de cada solicitação.
 */
@Service
public class ResultadoConsumer {

	@RabbitListener(queues = "${app.rabbitmq.fila-resultado}")
	public void exibir(ResultadoMatricula resultado) {
		// Ex.: Matrícula do aluno João da Silva (RA: 123456) processada com status SUCESSO.
		System.out.printf("Matrícula do aluno %s (RA: %s) processada com status %s.%n",
				resultado.nome(), resultado.ra(), resultado.status());
	}
}
