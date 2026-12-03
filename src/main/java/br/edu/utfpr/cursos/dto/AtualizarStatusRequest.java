package br.edu.utfpr.cursos.dto;

import br.edu.utfpr.cursos.model.StatusMatricula;
import jakarta.validation.constraints.NotNull;

/** Corpo da requisição para atualizar o status de uma matrícula. */
public record AtualizarStatusRequest(
        @NotNull(message = "O status é obrigatório") StatusMatricula status) {
}
