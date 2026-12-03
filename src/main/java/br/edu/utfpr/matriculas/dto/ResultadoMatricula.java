package br.edu.utfpr.matriculas.dto;

/**
 * DTO do resultado do processamento de uma solicitação de matrícula,
 * publicado na fila de resultado.
 *
 * Exemplo:
 * { "ra": "123456", "nome": "João da Silva", "curso": "Engenharia de Software", "status": "SUCESSO" }
 */
public record ResultadoMatricula(String ra, String nome, String curso, StatusMatricula status) {
}
