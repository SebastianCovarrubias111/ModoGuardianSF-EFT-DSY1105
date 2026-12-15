package cl.duoc.modoguardian.operaciones.dto;

import jakarta.validation.constraints.*;

public record ClienteRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres") String nombre,
        @NotBlank(message = "El RUT es obligatorio") @Pattern(regexp = "^\\d{7,8}-[\\dkK]$", message = "El RUT debe tener formato 12345678-9") String rut,
        @NotBlank(message = "El correo es obligatorio") @Email(message = "El correo no tiene un formato válido") String email,
        @Pattern(regexp = "^$|^\\+?\\d{8,12}$", message = "El teléfono debe tener entre 8 y 12 dígitos") String telefono,
        @NotBlank(message = "La dirección es obligatoria") @Size(max = 200) String direccion
) { }
