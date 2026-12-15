package cl.duoc.modoguardian.usuarios.dto;

import cl.duoc.modoguardian.usuarios.entity.Usuario;

public record UsuarioResponse(Long id, String nombre, String email, String telefono, String rol, boolean activo) {
    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getTelefono(), u.getRol().name(), u.isActivo());
    }
}
