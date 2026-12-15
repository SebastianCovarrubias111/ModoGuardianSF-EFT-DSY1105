package cl.duoc.modoguardian.usuarios.exception;

import org.springframework.http.HttpStatus;

public class ConflictoException extends ApiException {
    public ConflictoException(String mensaje) { super(mensaje); }

    @Override
    public HttpStatus getEstado() { return HttpStatus.CONFLICT; }
}
