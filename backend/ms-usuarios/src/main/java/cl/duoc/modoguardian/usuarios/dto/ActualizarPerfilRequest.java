package cl.duoc.modoguardian.usuarios.dto;

import jakarta.validation.constraints.*;

public record ActualizarPerfilRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres") String nombre,
        @Pattern(regexp = "^$|^\\+?\\d{8,12}$", message = "El teléfono debe tener entre 8 y 12 dígitos") String telefono,
        String passwordActual,
        @Pattern(regexp = "^$|^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d).{8,}$",
                message = "La nueva contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número")
        String passwordNueva
) { }
