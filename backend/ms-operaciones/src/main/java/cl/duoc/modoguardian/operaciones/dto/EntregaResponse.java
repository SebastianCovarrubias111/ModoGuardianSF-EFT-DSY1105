package cl.duoc.modoguardian.operaciones.dto;

import cl.duoc.modoguardian.operaciones.entity.Entrega;
import java.time.LocalDateTime;

public record EntregaResponse(Long id, Long pedidoId, String pedidoDescripcion, String clienteNombre, String operadorEmail,
                              boolean exitosa, Double latitud, Double longitud, String fotoBase64, String observacion,
                              LocalDateTime fecha) {
    public static EntregaResponse desde(Entrega e) {
        return new EntregaResponse(e.getId(), e.getPedido().getId(), e.getPedido().getDescripcion(),
                e.getPedido().getCliente().getNombre(), e.getOperadorEmail(), e.isExitosa(), e.getLatitud(),
                e.getLongitud(), e.getFotoBase64(), e.getObservacion(), e.getFechaCreacion());
    }
}
