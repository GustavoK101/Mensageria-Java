package br.edu.utfpr.cursos.exception;

import org.springframework.http.HttpStatus;

/** Violação de regra de negócio. Por padrão responde 422 (Unprocessable Content). */
public class RegraNegocioException extends RuntimeException {

    private final HttpStatus status;

    public RegraNegocioException(String mensagem) {
        this(HttpStatus.UNPROCESSABLE_CONTENT, mensagem);
    }

    public RegraNegocioException(HttpStatus status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
