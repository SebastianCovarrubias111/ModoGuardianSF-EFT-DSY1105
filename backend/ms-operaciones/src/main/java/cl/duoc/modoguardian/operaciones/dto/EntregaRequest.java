package cl.duoc.modoguardian.operaciones.dto;

import jakarta.validation.constraints.*;

public record EntregaRequest(
        @NotNull(message = "El pedido es obligatorio") Long pedidoId,
        @NotNull(message = "Indique si la entrega fue exitosa") Boolean exitosa,
        @DecimalMin(value = "-90") @DecimalMax(value = "90") Double latitud,
        @DecimalMin(value = "-180") @DecimalMax(value = "180") Double longitud,
        @Size(max = 7_000_000, message = "La foto es demasiado grande") String fotoBase64,
        @Size(max = 255, message = "La observación admite hasta 255 caracteres") String observacion
) { }
