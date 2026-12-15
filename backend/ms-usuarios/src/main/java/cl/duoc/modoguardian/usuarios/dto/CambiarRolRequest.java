package cl.duoc.modoguardian.usuarios.dto;

import cl.duoc.modoguardian.usuarios.entity.Rol;
import jakarta.validation.constraints.NotNull;

public record CambiarRolRequest(@NotNull(message = "El rol es obligatorio") Rol rol, Boolean activo) { }
