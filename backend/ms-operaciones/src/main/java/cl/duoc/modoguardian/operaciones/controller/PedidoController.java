package cl.duoc.modoguardian.operaciones.controller;

import cl.duoc.modoguardian.operaciones.dto.EstadoRequest;
import cl.duoc.modoguardian.operaciones.dto.PedidoRequest;
import cl.duoc.modoguardian.operaciones.dto.PedidoResponse;
import cl.duoc.modoguardian.operaciones.entity.EstadoPedido;
import cl.duoc.modoguardian.operaciones.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','OPERADOR')")
    public List<PedidoResponse> listar(@RequestParam(required = false) EstadoPedido estado) {
        return estado == null ? service.listar() : service.listarPorEstado(estado);
    }

    /** CLIENTE: solo ve los pedidos asociados a su correo. */
    @GetMapping("/mios")
    @PreAuthorize("hasRole('CLIENTE')")
    public List<PedidoResponse> misPedidos(Authentication auth) {
        return service.listarDeCliente(auth.getName());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','OPERADOR')")
    public PedidoResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    public PedidoResponse crear(@Valid @RequestBody PedidoRequest req, Authentication auth) {
        return service.crear(req, auth.getName());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    public PedidoResponse actualizar(@PathVariable Long id, @Valid @RequestBody PedidoRequest req) {
        return service.actualizar(id, req);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','OPERADOR')")
    public PedidoResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest req) {
        return service.cambiarEstado(id, req.estado());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
