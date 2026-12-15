package cl.duoc.modoguardian.operaciones.service;

import cl.duoc.modoguardian.operaciones.dto.EntregaRequest;
import cl.duoc.modoguardian.operaciones.dto.EntregaResponse;
import cl.duoc.modoguardian.operaciones.entity.Entrega;
import cl.duoc.modoguardian.operaciones.entity.EstadoPedido;
import cl.duoc.modoguardian.operaciones.entity.Pedido;
import cl.duoc.modoguardian.operaciones.exception.ConflictoException;
import cl.duoc.modoguardian.operaciones.exception.NegocioException;
import cl.duoc.modoguardian.operaciones.exception.RecursoNoEncontradoException;
import cl.duoc.modoguardian.operaciones.repository.EntregaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EntregaService {

    private final EntregaRepository repo;
    private final PedidoService pedidoService;

    public EntregaService(EntregaRepository repo, PedidoService pedidoService) {
        this.repo = repo;
        this.pedidoService = pedidoService;
    }

    public List<EntregaResponse> listar() {
        return repo.findAllByOrderByIdDesc().stream().map(EntregaResponse::desde).toList();
    }

    public EntregaResponse obtener(Long id) {
        return EntregaResponse.desde(buscar(id));
    }

    /** Registra la entrega y actualiza el estado del pedido (ENTREGADO si fue exitosa, PENDIENTE si falló). */
    @Transactional
    public EntregaResponse registrar(EntregaRequest req, String operador) {
        Pedido p = pedidoService.buscarEntidad(req.pedidoId());
        if (repo.existsByPedidoId(p.getId())) {
            throw new ConflictoException("El pedido ya tiene una entrega registrada");
        }
        if (p.getEstado() == EstadoPedido.ENTREGADO || p.getEstado() == EstadoPedido.CANCELADO) {
            throw new NegocioException("El pedido está " + p.getEstado().name().toLowerCase());
        }
        if (Boolean.TRUE.equals(req.exitosa()) && (req.fotoBase64() == null || req.fotoBase64().isBlank())) {
            throw new NegocioException("Una entrega exitosa requiere foto de evidencia");
        }
        Entrega e = new Entrega();
        e.setPedido(p);
        e.setOperadorEmail(operador);
        aplicar(e, req);
        p.setEstado(Boolean.TRUE.equals(req.exitosa()) ? EstadoPedido.ENTREGADO : EstadoPedido.PENDIENTE);
        pedidoService.guardar(p);
        return EntregaResponse.desde(repo.save(e));
    }

    @Transactional
    public EntregaResponse actualizar(Long id, EntregaRequest req) {
        Entrega e = buscar(id);
        if (!e.getPedido().getId().equals(req.pedidoId())) {
            throw new NegocioException("No se puede cambiar el pedido de una entrega");
        }
        aplicar(e, req);
        Pedido p = e.getPedido();
        p.setEstado(Boolean.TRUE.equals(req.exitosa()) ? EstadoPedido.ENTREGADO : EstadoPedido.PENDIENTE);
        pedidoService.guardar(p);
        return EntregaResponse.desde(repo.save(e));
    }

    @Transactional
    public void eliminar(Long id) {
        Entrega e = buscar(id);
        Pedido p = e.getPedido();
        p.setEstado(EstadoPedido.PENDIENTE);
        pedidoService.guardar(p);
        repo.delete(e);
    }

    private void aplicar(Entrega e, EntregaRequest req) {
        e.setExitosa(Boolean.TRUE.equals(req.exitosa()));
        e.setLatitud(req.latitud());
        e.setLongitud(req.longitud());
        if (req.fotoBase64() != null && !req.fotoBase64().isBlank()) {
            e.setFotoBase64(req.fotoBase64());
        }
        e.setObservacion(req.observacion());
    }

    private Entrega buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Entrega " + id + " no encontrada"));
    }
}
