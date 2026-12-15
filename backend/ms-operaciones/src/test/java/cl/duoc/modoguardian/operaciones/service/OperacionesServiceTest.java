package cl.duoc.modoguardian.operaciones.service;

import cl.duoc.modoguardian.operaciones.dto.*;
import cl.duoc.modoguardian.operaciones.entity.*;
import cl.duoc.modoguardian.operaciones.exception.ConflictoException;
import cl.duoc.modoguardian.operaciones.exception.NegocioException;
import cl.duoc.modoguardian.operaciones.exception.RecursoNoEncontradoException;
import cl.duoc.modoguardian.operaciones.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OperacionesServiceTest {

    ClienteRepository clienteRepo = mock(ClienteRepository.class);
    PedidoRepository pedidoRepo = mock(PedidoRepository.class);
    EntregaRepository entregaRepo = mock(EntregaRepository.class);
    ClienteService clientes;
    PedidoService pedidos;
    EntregaService entregas;
    Cliente cliente;
    Pedido pedido;

    @BeforeEach
    void setUp() {
        clientes = new ClienteService(clienteRepo, pedidoRepo);
        pedidos = new PedidoService(pedidoRepo, clientes, entregaRepo);
        entregas = new EntregaService(entregaRepo, pedidos);
        cliente = new Cliente("Juan Soto", "12345678-9", "juan@mail.cl", null, "Av. Siempre Viva 123");
        cliente.setId(1L);
        pedido = new Pedido(cliente, "Caja de repuestos", new BigDecimal("15000"), "sup@mail.cl");
        pedido.setId(10L);
        when(clienteRepo.findById(1L)).thenReturn(Optional.of(cliente));
        when(pedidoRepo.findById(10L)).thenReturn(Optional.of(pedido));
        when(clienteRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(pedidoRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(entregaRepo.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void crearClienteConRutDuplicadoFalla() {
        when(clienteRepo.existsByRutIgnoreCase("12345678-9")).thenReturn(true);
        assertThatThrownBy(() -> clientes.crear(new ClienteRequest("Juan", "12345678-9", "j@mail.cl", "", "Calle 1"), "x"))
                .isInstanceOf(ConflictoException.class);
    }

    @Test
    void crearYActualizarCliente() {
        ClienteResponse r = clientes.crear(new ClienteRequest(" Ana ", "11111111-k", "ANA@mail.cl", "", "Calle 2"), "x");
        assertThat(r.rut()).isEqualTo("11111111-K");
        assertThat(r.email()).isEqualTo("ana@mail.cl");
        ClienteResponse u = clientes.actualizar(1L, new ClienteRequest("Juan Pablo", "12345678-9", "jp@mail.cl", "912345678", "Calle 3"));
        assertThat(u.nombre()).isEqualTo("Juan Pablo");
    }

    @Test
    void noSeEliminaClienteConPedidos() {
        when(pedidoRepo.existsByClienteId(1L)).thenReturn(true);
        assertThatThrownBy(() -> clientes.eliminar(1L)).isInstanceOf(ConflictoException.class);
    }

    @Test
    void clienteInexistenteLanza404() {
        when(clienteRepo.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> clientes.obtener(99L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void transicionesDeEstadoValidasEInvalidas() {
        assertThat(pedidos.cambiarEstado(10L, EstadoPedido.EN_RUTA).estado()).isEqualTo("EN_RUTA");
        pedido.setEstado(EstadoPedido.ENTREGADO);
        assertThatThrownBy(() -> pedidos.cambiarEstado(10L, EstadoPedido.PENDIENTE)).isInstanceOf(NegocioException.class);
    }

    @Test
    void entregaExitosaSinFotoFalla() {
        assertThatThrownBy(() -> entregas.registrar(new EntregaRequest(10L, true, -33.4, -70.6, null, null), "op@mail.cl"))
                .isInstanceOf(NegocioException.class).hasMessageContaining("foto");
    }

    @Test
    void entregaExitosaMarcaPedidoEntregado() {
        EntregaResponse r = entregas.registrar(new EntregaRequest(10L, true, -33.45, -70.66, "aGVsbG8=", "Recibe conserje"), "op@mail.cl");
        assertThat(r.latitud()).isEqualTo(-33.45);
        assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.ENTREGADO);
    }

    @Test
    void entregaDuplicadaFalla() {
        when(entregaRepo.existsByPedidoId(10L)).thenReturn(true);
        assertThatThrownBy(() -> entregas.registrar(new EntregaRequest(10L, false, null, null, null, "No estaba"), "op"))
                .isInstanceOf(ConflictoException.class);
    }

    @Test
    void noSeEditaPedidoCancelado() {
        pedido.setEstado(EstadoPedido.CANCELADO);
        assertThatThrownBy(() -> pedidos.actualizar(10L, new PedidoRequest(1L, "Otra cosa", BigDecimal.TEN)))
                .isInstanceOf(NegocioException.class);
    }
}
