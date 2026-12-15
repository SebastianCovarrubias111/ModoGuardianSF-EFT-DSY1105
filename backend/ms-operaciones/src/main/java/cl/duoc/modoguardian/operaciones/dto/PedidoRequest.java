package cl.duoc.modoguardian.operaciones.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PedidoRequest(
        @NotNull(message = "El cliente es obligatorio") Long clienteId,
        @NotBlank(message = "La descripción es obligatoria") @Size(min = 3, max = 255, message = "La descripción debe tener entre 3 y 255 caracteres") String descripcion,
        @NotNull(message = "El monto es obligatorio") @DecimalMin(value = "1", message = "El monto debe ser mayor a 0") BigDecimal monto
) { }
