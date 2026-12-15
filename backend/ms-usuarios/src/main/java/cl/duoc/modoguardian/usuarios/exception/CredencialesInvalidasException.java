package cl.duoc.modoguardian.usuarios.exception;

import org.springframework.http.HttpStatus;

public class CredencialesInvalidasException extends ApiException {
    public CredencialesInvalidasException(String mensaje) { super(mensaje); }

    @Override
    public HttpStatus getEstado() { return HttpStatus.UNAUTHORIZED; }
}
