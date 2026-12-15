package cl.duoc.modoguardian.usuarios.exception;

import org.springframework.http.HttpStatus;

public class NegocioException extends ApiException {
    public NegocioException(String mensaje) { super(mensaje); }

    @Override
    public HttpStatus getEstado() { return HttpStatus.BAD_REQUEST; }
}
