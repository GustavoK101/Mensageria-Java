package br.edu.utfpr.cursos.dto;

import java.time.LocalDate;

import br.edu.utfpr.cursos.model.StatusMatricula;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

/**
 * Corpo da requisição para realizar uma matrícula.
 * dataMatricula e status são opcionais (padrão: data de hoje e ATIVA).
 */
public record MatriculaRequest(
        @NotNull(message = "O id do aluno é obrigatório") Long alunoId,
        @NotNull(message = "O id do curso é obrigatório") Long cursoId,
        @PastOrPresent(message = "A data da matrícula não pode estar no futuro") LocalDate dataMatricula,
        StatusMatricula status) {
}
