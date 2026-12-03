package br.edu.utfpr.matriculas.dto;

/** Possíveis status do resultado de uma solicitação de matrícula. */
public enum StatusMatricula {
	/** Todos os campos (RA, nome e curso) foram preenchidos. */
	SUCESSO,
	/** Algum campo obrigatório veio vazio ou ausente. */
	FALHA
}
