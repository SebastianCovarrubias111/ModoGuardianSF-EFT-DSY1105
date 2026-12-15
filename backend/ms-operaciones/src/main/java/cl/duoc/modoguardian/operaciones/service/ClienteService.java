package cl.duoc.modoguardian.operaciones.service;

import cl.duoc.modoguardian.operaciones.dto.ClienteRequest;
import cl.duoc.modoguardian.operaciones.dto.ClienteResponse;
import cl.duoc.modoguardian.operaciones.entity.Cliente;
import cl.duoc.modoguardian.operaciones.exception.ConflictoException;
import cl.duoc.modoguardian.operaciones.exception.RecursoNoEncontradoException;
import cl.duoc.modoguardian.operaciones.repository.ClienteRepository;
import cl.duoc.modoguardian.operaciones.repository.PedidoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService implements CrudService<ClienteRequest, ClienteResponse> {

    private final ClienteRepository repo;
    private final PedidoRepository pedidoRepo;

    public ClienteService(ClienteRepository repo, PedidoRepository pedidoRepo) {
        this.repo = repo;
        this.pedidoRepo = pedidoRepo;
    }

    @Override
    public List<ClienteResponse> listar() {
        return repo.findAll(Sort.by("nombre")).stream().map(ClienteResponse::desde).toList();
    }

    public List<ClienteResponse> buscar(String texto) {
        return repo.findByNombreContainingIgnoreCaseOrderByNombre(texto).stream().map(ClienteResponse::desde).toList();
    }

    @Override
    public ClienteResponse obtener(Long id) {
        return ClienteResponse.desde(buscarEntidad(id));
    }

    @Override
    @Transactional
    public ClienteResponse crear(ClienteRequest req, String usuario) {
        if (repo.existsByRutIgnoreCase(req.rut())) {
            throw new ConflictoException("Ya existe un cliente con el RUT " + req.rut());
        }
        Cliente c = new Cliente(req.nombre().trim(), req.rut().toUpperCase(), req.email().trim().toLowerCase(),
                vacio(req.telefono()), req.direccion().trim());
        return ClienteResponse.desde(repo.save(c));
    }

    @Override
    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest req) {
        Cliente c = buscarEntidad(id);
        if (repo.existsByRutIgnoreCaseAndIdNot(req.rut(), id)) {
            throw new ConflictoException("Ya existe otro cliente con el RUT " + req.rut());
        }
        c.setNombre(req.nombre().trim());
        c.setRut(req.rut().toUpperCase());
        c.setEmail(req.email().trim().toLowerCase());
        c.setTelefono(vacio(req.telefono()));
        c.setDireccion(req.direccion().trim());
        return ClienteResponse.desde(repo.save(c));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Cliente c = buscarEntidad(id);
        if (pedidoRepo.existsByClienteId(id)) {
            throw new ConflictoException("No se puede eliminar: el cliente tiene pedidos asociados");
        }
        repo.delete(c);
    }

    Cliente buscarEntidad(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Cliente " + id + " no encontrado"));
    }

    private static String vacio(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
