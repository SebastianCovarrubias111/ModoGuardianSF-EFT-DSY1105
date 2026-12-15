package cl.duoc.modoguardian.operaciones.exception;

import org.springframework.http.HttpStatus;

public class RecursoNoEncontradoException extends ApiException {
    public RecursoNoEncontradoException(String mensaje) { super(mensaje); }

    @Override
    public HttpStatus getEstado() { return HttpStatus.NOT_FOUND; }
}
