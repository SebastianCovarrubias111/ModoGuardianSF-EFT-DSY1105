package cl.duoc.modoguardian.operaciones.entity;

public enum EstadoPedido {
    PENDIENTE, EN_RUTA, ENTREGADO, CANCELADO;

    /** Reglas de transición del pedido. */
    public boolean puedeCambiarA(EstadoPedido nuevo) {
        return switch (this) {
            case PENDIENTE -> nuevo == EN_RUTA || nuevo == CANCELADO;
            case EN_RUTA -> nuevo == ENTREGADO || nuevo == PENDIENTE || nuevo == CANCELADO;
            case ENTREGADO, CANCELADO -> false;
        };
    }
}
