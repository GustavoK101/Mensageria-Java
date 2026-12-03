package br.edu.utfpr.matriculas.dto;

/**
 * DTO da solicitação de matrícula enviada pelo cliente no POST /matriculas.
 *
 * Exemplo:
 * { "ra": "123456", "nome": "João da Silva", "curso": "Engenharia de Software" }
 */
public record SolicitacaoMatricula(String ra, String nome, String curso) {
}
