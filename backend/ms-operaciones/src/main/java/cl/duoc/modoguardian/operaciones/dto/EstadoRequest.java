package cl.duoc.modoguardian.operaciones.dto;

import cl.duoc.modoguardian.operaciones.entity.EstadoPedido;
import jakarta.validation.constraints.NotNull;

public record EstadoRequest(@NotNull(message = "El estado es obligatorio") EstadoPedido estado) { }
