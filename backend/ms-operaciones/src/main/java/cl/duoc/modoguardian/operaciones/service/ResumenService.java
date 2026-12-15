package cl.duoc.modoguardian.operaciones.service;

import cl.duoc.modoguardian.operaciones.dto.ResumenResponse;
import cl.duoc.modoguardian.operaciones.entity.EstadoPedido;
import cl.duoc.modoguardian.operaciones.repository.ClienteRepository;
import cl.duoc.modoguardian.operaciones.repository.EntregaRepository;
import cl.duoc.modoguardian.operaciones.repository.PedidoRepository;
import org.springframework.stereotype.Service;

@Service
public class ResumenService {

    private final ClienteRepository clientes;
    private final PedidoRepository pedidos;
    private final EntregaRepository entregas;

    public ResumenService(ClienteRepository clientes, PedidoRepository pedidos, EntregaRepository entregas) {
        this.clientes = clientes;
        this.pedidos = pedidos;
        this.entregas = entregas;
    }

    public ResumenResponse obtener() {
        return new ResumenResponse(clientes.count(), pedidos.count(),
                pedidos.countByEstado(EstadoPedido.PENDIENTE), pedidos.countByEstado(EstadoPedido.EN_RUTA),
                pedidos.countByEstado(EstadoPedido.ENTREGADO), pedidos.countByEstado(EstadoPedido.CANCELADO),
                entregas.count());
    }
}
