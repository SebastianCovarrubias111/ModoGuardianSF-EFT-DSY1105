package cl.duoc.modoguardian.usuarios.dto;

public record AuthResponse(String token, String tipo, long expiraEnMinutos, UsuarioResponse usuario) { }
