package cl.duoc.modoguardian.usuarios.dto;

/** codigo solo se informa cuando app.recovery.expose-code=true (entorno académico sin SMTP). */
public record RecuperarResponse(String mensaje, String codigo, int expiraEnMinutos) { }
