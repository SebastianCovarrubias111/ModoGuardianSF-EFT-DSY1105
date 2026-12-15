package cl.duoc.modoguardian.operaciones.exception;

import org.springframework.http.HttpStatus;

public class ConflictoException extends ApiException {
    public ConflictoException(String mensaje) { super(mensaje); }

    @Override
    public HttpStatus getEstado() { return HttpStatus.CONFLICT; }
}
