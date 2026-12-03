package br.edu.utfpr.matriculas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import br.edu.utfpr.matriculas.dto.ResultadoMatricula;
import br.edu.utfpr.matriculas.dto.SolicitacaoMatricula;
import br.edu.utfpr.matriculas.dto.StatusMatricula;

/** Testes da regra de validação (não precisam de RabbitMQ). */
class SolicitacaoConsumerTest {

	@Test
	void todosOsCamposPreenchidosGeraSucesso() {
		ResultadoMatricula r = SolicitacaoConsumer.processarSolicitacao(
				new SolicitacaoMatricula("123456", "João da Silva", "Engenharia de Software"));
		assertEquals(StatusMatricula.SUCESSO, r.status());
		assertEquals("123456", r.ra());
		assertEquals("João da Silva", r.nome());
		assertEquals("Engenharia de Software", r.curso());
	}

	@Test
	void campoVazioGeraFalha() {
		ResultadoMatricula r = SolicitacaoConsumer.processarSolicitacao(
				new SolicitacaoMatricula("123456", "   ", "Engenharia de Software"));
		assertEquals(StatusMatricula.FALHA, r.status());
	}

	@Test
	void campoAusenteGeraFalha() {
		ResultadoMatricula r = SolicitacaoConsumer.processarSolicitacao(
				new SolicitacaoMatricula(null, "João da Silva", "Engenharia de Software"));
		assertEquals(StatusMatricula.FALHA, r.status());
	}
}
