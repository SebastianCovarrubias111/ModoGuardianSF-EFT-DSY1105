package cl.duoc.modoguardian.usuarios.dto;

import jakarta.validation.constraints.*;

public record RestablecerRequest(
        @NotBlank(message = "El correo es obligatorio") @Email(message = "El correo no tiene un formato válido") String email,
        @NotBlank(message = "El código es obligatorio") @Pattern(regexp = "^\\d{6}$", message = "El código debe tener 6 dígitos") String codigo,
        @NotBlank(message = "La contraseña es obligatoria")
        @Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d).{8,}$",
                message = "La contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número")
        String passwordNueva
) { }
