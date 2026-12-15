package cl.duoc.modoguardian.operaciones.dto;

import cl.duoc.modoguardian.operaciones.entity.Pedido;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PedidoResponse(Long id, Long clienteId, String clienteNombre, String clienteDireccion, String descripcion,
                             BigDecimal monto, String estado, String creadoPor, LocalDateTime fechaCreacion) {
    public static PedidoResponse desde(Pedido p) {
        return new PedidoResponse(p.getId(), p.getCliente().getId(), p.getCliente().getNombre(), p.getCliente().getDireccion(),
                p.getDescripcion(), p.getMonto(), p.getEstado().name(), p.getCreadoPor(), p.getFechaCreacion());
    }
}
