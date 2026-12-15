package cl.duoc.modoguardian.operaciones.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción base abstracta. Cada subclase define su propio estado HTTP (polimorfismo),
 * y el GlobalExceptionHandler las trata a todas a través de este tipo.
 */
public abstract class ApiException extends RuntimeException {
    protected ApiException(String mensaje) { super(mensaje); }
    public abstract HttpStatus getEstado();
}
