package br.edu.utfpr.matriculas.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.utfpr.matriculas.dto.SolicitacaoMatricula;
import br.edu.utfpr.matriculas.service.MatriculaProducer;

/**
 * Controlador REST que recebe as solicitações de matrícula.
 *
 * Ele não valida nem processa a solicitação: apenas a publica no RabbitMQ.
 * O processamento acontece de forma assíncrona em {@code SolicitacaoConsumer}.
 */
@RestController
@RequestMapping("/matriculas")
public class MatriculaController {

	private final MatriculaProducer producer;

	public MatriculaController(MatriculaProducer producer) {
		this.producer = producer;
	}

	/**
	 * POST /matriculas
	 * 1. Recebe a solicitação em JSON;
	 * 2. Publica a mensagem no RabbitMQ.
	 *
	 * Responde 202 Accepted: a solicitação foi aceita, mas o resultado
	 * (SUCESSO/FALHA) só sai depois, quando o consumidor processar a mensagem.
	 */
	@PostMapping
	public ResponseEntity<Map<String, Object>> solicitar(@RequestBody SolicitacaoMatricula solicitacao) {
		producer.enviarSolicitacao(solicitacao);
		return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of(
				"mensagem", "Solicitação de matrícula enviada para processamento",
				"solicitacao", solicitacao));
	}
}
