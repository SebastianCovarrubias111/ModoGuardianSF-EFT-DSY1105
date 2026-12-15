package cl.duoc.modoguardian.operaciones.service;

import cl.duoc.modoguardian.operaciones.dto.PedidoRequest;
import cl.duoc.modoguardian.operaciones.dto.PedidoResponse;
import cl.duoc.modoguardian.operaciones.entity.EstadoPedido;
import cl.duoc.modoguardian.operaciones.entity.Pedido;
import cl.duoc.modoguardian.operaciones.exception.ConflictoException;
import cl.duoc.modoguardian.operaciones.exception.NegocioException;
import cl.duoc.modoguardian.operaciones.exception.RecursoNoEncontradoException;
import cl.duoc.modoguardian.operaciones.repository.EntregaRepository;
import cl.duoc.modoguardian.operaciones.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PedidoService implements CrudService<PedidoRequest, PedidoResponse> {

    private final PedidoRepository repo;
    private final ClienteService clienteService;
    private final EntregaRepository entregaRepo;

    public PedidoService(PedidoRepository repo, ClienteService clienteService, EntregaRepository entregaRepo) {
        this.repo = repo;
        this.clienteService = clienteService;
        this.entregaRepo = entregaRepo;
    }

    @Override
    public List<PedidoResponse> listar() {
        return repo.findAllByOrderByIdDesc().stream().map(PedidoResponse::desde).toList();
    }

    public List<PedidoResponse> listarPorEstado(EstadoPedido estado) {
        return repo.findByEstadoOrderByIdDesc(estado).stream().map(PedidoResponse::desde).toList();
    }

    public List<PedidoResponse> listarDeCliente(String email) {
        return repo.findByClienteEmailIgnoreCaseOrderByIdDesc(email).stream().map(PedidoResponse::desde).toList();
    }

    @Override
    public PedidoResponse obtener(Long id) {
        return PedidoResponse.desde(buscarEntidad(id));
    }

    @Override
    @Transactional
    public PedidoResponse crear(PedidoRequest req, String usuario) {
        Pedido p = new Pedido(clienteService.buscarEntidad(req.clienteId()), req.descripcion().trim(), req.monto(), usuario);
        return PedidoResponse.desde(repo.save(p));
    }

    @Override
    @Transactional
    public PedidoResponse actualizar(Long id, PedidoRequest req) {
        Pedido p = buscarEntidad(id);
        if (p.getEstado() == EstadoPedido.ENTREGADO || p.getEstado() == EstadoPedido.CANCELADO) {
            throw new NegocioException("No se puede editar un pedido " + p.getEstado().name().toLowerCase());
        }
        p.setCliente(clienteService.buscarEntidad(req.clienteId()));
        p.setDescripcion(req.descripcion().trim());
        p.setMonto(req.monto());
        return PedidoResponse.desde(repo.save(p));
    }

    @Transactional
    public PedidoResponse cambiarEstado(Long id, EstadoPedido nuevo) {
        Pedido p = buscarEntidad(id);
        if (!p.getEstado().puedeCambiarA(nuevo)) {
            throw new NegocioException("No se puede pasar de " + p.getEstado() + " a " + nuevo);
        }
        p.setEstado(nuevo);
        return PedidoResponse.desde(repo.save(p));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Pedido p = buscarEntidad(id);
        if (entregaRepo.existsByPedidoId(id)) {
            throw new ConflictoException("No se puede eliminar: el pedido tiene una entrega registrada");
        }
        repo.delete(p);
    }

    Pedido buscarEntidad(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Pedido " + id + " no encontrado"));
    }

    Pedido guardar(Pedido p) {
        return repo.save(p);
    }
}
