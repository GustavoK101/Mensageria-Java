package br.edu.utfpr.matriculas.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import br.edu.utfpr.matriculas.config.RabbitProperties;
import br.edu.utfpr.matriculas.dto.SolicitacaoMatricula;

/**
 * Publica a solicitação de matrícula na exchange "matricula.direct"
 * com a routing key "RA.solicitadas", que a direciona para a fila
 * "aluno.RA.matriculas.solicitadas".
 */
@Service
public class MatriculaProducer {

	private static final Logger log = LoggerFactory.getLogger(MatriculaProducer.class);

	private final RabbitTemplate rabbitTemplate;
	private final RabbitProperties props;

	public MatriculaProducer(RabbitTemplate rabbitTemplate, RabbitProperties props) {
		this.rabbitTemplate = rabbitTemplate;
		this.props = props;
	}

	public void enviarSolicitacao(SolicitacaoMatricula solicitacao) {
		// O RabbitTemplate usa o conversor JSON configurado em RabbitConfig
		rabbitTemplate.convertAndSend(props.exchange(), props.routingKeySolicitacoes(), solicitacao);
		log.info("Solicitação publicada [exchange={}, routingKey={}]: {}",
				props.exchange(), props.routingKeySolicitacoes(), solicitacao);
	}
}
