package cl.duoc.modoguardian.usuarios.dto;

import cl.duoc.modoguardian.usuarios.entity.Rol;
import jakarta.validation.constraints.*;

public record CrearUsuarioRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(min = 3, max = 80) String nombre,
        @NotBlank(message = "El correo es obligatorio") @Email(message = "El correo no tiene un formato válido") String email,
        @NotBlank(message = "La contraseña es obligatoria")
        @Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d).{8,}$",
                message = "La contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número")
        String password,
        @Pattern(regexp = "^$|^\\+?\\d{8,12}$", message = "El teléfono debe tener entre 8 y 12 dígitos") String telefono,
        @NotNull(message = "El rol es obligatorio") Rol rol
) { }
