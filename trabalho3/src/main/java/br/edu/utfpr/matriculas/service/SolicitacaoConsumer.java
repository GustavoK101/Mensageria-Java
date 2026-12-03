package br.edu.utfpr.matriculas.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import br.edu.utfpr.matriculas.config.RabbitProperties;
import br.edu.utfpr.matriculas.dto.ResultadoMatricula;
import br.edu.utfpr.matriculas.dto.SolicitacaoMatricula;
import br.edu.utfpr.matriculas.dto.StatusMatricula;

/**
 * Consumidor da fila de solicitações ("aluno.RA.matriculas.solicitadas").
 *
 * Para cada solicitação recebida: valida os campos, gera o resultado
 * (SUCESSO ou FALHA) e o publica na exchange com a routing key "RA.resultado".
 */
@Service
public class SolicitacaoConsumer {

	private static final Logger log = LoggerFactory.getLogger(SolicitacaoConsumer.class);

	private final RabbitTemplate rabbitTemplate;
	private final RabbitProperties props;

	public SolicitacaoConsumer(RabbitTemplate rabbitTemplate, RabbitProperties props) {
		this.rabbitTemplate = rabbitTemplate;
		this.props = props;
	}

	/**
	 * Chamado automaticamente pelo Spring AMQP a cada mensagem da fila de solicitações.
	 * O JSON da mensagem já chega convertido em {@link SolicitacaoMatricula}.
	 */
	@RabbitListener(queues = "${app.rabbitmq.fila-solicitacoes}")
	public void processar(SolicitacaoMatricula solicitacao) {
		log.info("Solicitação recebida: {}", solicitacao);

		ResultadoMatricula resultado = processarSolicitacao(solicitacao);

		// Envia o resultado para a fila de resultado (via exchange + routing key)
		rabbitTemplate.convertAndSend(props.exchange(), props.routingKeyResultado(), resultado);
		log.info("Resultado publicado [exchange={}, routingKey={}]: {}",
				props.exchange(), props.routingKeyResultado(), resultado);
	}

	/**
	 * Regra de validação: a solicitação só é válida (SUCESSO) quando RA, nome
	 * e curso estão todos preenchidos. Caso contrário, o status é FALHA.
	 */
	static ResultadoMatricula processarSolicitacao(SolicitacaoMatricula solicitacao) {
		boolean valida = preenchido(solicitacao.ra())
				&& preenchido(solicitacao.nome())
				&& preenchido(solicitacao.curso());

		StatusMatricula status = valida ? StatusMatricula.SUCESSO : StatusMatricula.FALHA;
		return new ResultadoMatricula(solicitacao.ra(), solicitacao.nome(), solicitacao.curso(), status);
	}

	/** Um campo está preenchido se não for nulo nem vazio/só espaços. */
	private static boolean preenchido(String valor) {
		return valor != null && !valor.isBlank();
	}
}
