package cl.duoc.modoguardian.operaciones.dto;

public record ResumenResponse(long clientes, long pedidos, long pendientes, long enRuta, long entregados, long cancelados, long entregas) { }
