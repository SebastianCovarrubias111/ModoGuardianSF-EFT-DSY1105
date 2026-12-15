package cl.duoc.modoguardian.viewmodel

import cl.duoc.modoguardian.Fixtures
import cl.duoc.modoguardian.MainDispatcherRule
import cl.duoc.modoguardian.domain.model.*
import cl.duoc.modoguardian.presentation.viewmodel.*
import cl.duoc.modoguardian.repository.*
import io.mockk.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<EntregaRepository>()

    @Test fun cargaResumenOError() {
        val resumen = Resumen(1, 2, 1, 0, 1, 0, 1)
        coEvery { repo.resumen() } returns Resultado.Exito(resumen)
        val vm = HomeViewModel(repo)
        assertEquals(UiState.Cargando, vm.resumen.value)
        vm.cargar()
        assertEquals(UiState.Exito(resumen), vm.resumen.value)
        coEvery { repo.resumen() } returns Resultado.Error(AppError.SinConexion)
        vm.cargar()
        assertEquals(UiState.Error(AppError.SinConexion.mensaje), vm.resumen.value)
    }
}

class ClientesViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<ClienteRepository>()
    private val datos = MutableStateFlow<List<Cliente>>(emptyList())

    @Test fun estadosCargandoVacioDatosYBusqueda() {
        every { repo.clientes } returns datos
        coEvery { repo.refrescar() } returns Resultado.Exito(Unit)
        val vm = ClientesViewModel(repo)
        assertEquals(UiState.Cargando, vm.estado.value)
        vm.refrescar()
        assertEquals(UiState.Vacio, vm.estado.value)
        datos.value = listOf(Fixtures.cliente, Fixtures.cliente.copy(id = 2, nombre = "Ferretería", rut = "11111111-1"))
        assertEquals(2, (vm.estado.value as UiState.Exito).datos.size)
        vm.onBusqueda("ferre")
        assertEquals("Ferretería", (vm.estado.value as UiState.Exito).datos.single().nombre)
        vm.onBusqueda("12345678")
        assertEquals("Juan Soto", (vm.estado.value as UiState.Exito).datos.single().nombre)
        vm.onBusqueda("zzz")
        assertEquals(UiState.Vacio, vm.estado.value)
        assertEquals("zzz", vm.busqueda.value)
    }

    @Test fun errorSinCacheMuestraError() {
        every { repo.clientes } returns datos
        coEvery { repo.refrescar() } returns Resultado.Error(AppError.SinConexion)
        val vm = ClientesViewModel(repo)
        vm.refrescar()
        assertEquals(UiState.Error(AppError.SinConexion.mensaje), vm.estado.value)
        assertEquals(AppError.SinConexion.mensaje, vm.mensaje.value)
        assertFalse(vm.refrescando.value)
        vm.mensajeMostrado()
        assertNull(vm.mensaje.value)
    }

    @Test fun eliminar() {
        every { repo.clientes } returns datos
        coEvery { repo.eliminar(1) } returns Resultado.Exito(Unit)
        val vm = ClientesViewModel(repo)
        vm.eliminar(Fixtures.cliente)
        assertEquals("Cliente \"Juan Soto\" eliminado", vm.mensaje.value)
        coEvery { repo.eliminar(1) } returns Resultado.Error(AppError.Validacion("Tiene pedidos"))
        vm.eliminar(Fixtures.cliente)
        assertEquals("Tiene pedidos", vm.mensaje.value)
    }
}

class ClienteFormViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<ClienteRepository>()

    @Test fun validacionesYCreacion() {
        val vm = ClienteFormViewModel(repo)
        vm.cargar(null)
        assertFalse(vm.ui.value.esEdicion)
        vm.onRut("12.345.678-9x")
        assertEquals("12345678-9", vm.ui.value.rut)
        assertFalse(vm.validar())
        assertEquals(setOf("nombre", "rut", "email", "direccion"), vm.ui.value.errores.keys)
        vm.onNombre("Juan Soto"); vm.onRut("12345678-5"); vm.onEmail("juan@mail.cl"); vm.onTelefono("+56 9 1234 5678"); vm.onDireccion("Av. Uno 100")
        assertEquals("+56912345678", vm.ui.value.telefono)
        coEvery { repo.guardar(null, "Juan Soto", "12345678-5", "juan@mail.cl", "+56912345678", "Av. Uno 100") } returns Resultado.Exito(Fixtures.cliente)
        vm.guardar()
        assertTrue(vm.ui.value.guardado)
    }

    @Test fun edicionYErrorDelServidor() {
        coEvery { repo.obtener(1) } returns Fixtures.cliente
        coEvery { repo.guardar(1, any(), any(), any(), any(), any()) } returns Resultado.Error(AppError.Validacion("RUT duplicado", mapOf("rut" to "Ya existe")))
        val vm = ClienteFormViewModel(repo)
        vm.cargar(1)
        assertTrue(vm.ui.value.esEdicion)
        assertEquals("Juan Soto", vm.ui.value.nombre)
        vm.guardar()
        assertEquals("RUT duplicado", vm.ui.value.error)
        assertEquals("Ya existe", vm.ui.value.errores["rut"])
    }
}

class PedidosViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<PedidoRepository>()
    private val datos = MutableStateFlow<List<Pedido>>(emptyList())

    @Test fun filtroPorEstado() {
        every { repo.pedidos } returns datos
        coEvery { repo.refrescar(true) } returns Resultado.Exito(Unit)
        val vm = PedidosViewModel(repo)
        vm.refrescar(soloMios = true)
        coVerify { repo.refrescar(true) }
        datos.value = listOf(Fixtures.pedido, Fixtures.pedido.copy(id = 11, estado = EstadoPedido.EN_RUTA))
        vm.onFiltro(EstadoPedido.EN_RUTA)
        assertEquals(11L, (vm.estado.value as UiState.Exito).datos.single().id)
        vm.onFiltro(EstadoPedido.CANCELADO)
        assertEquals(UiState.Vacio, vm.estado.value)
        vm.onFiltro(null)
        assertEquals(2, (vm.estado.value as UiState.Exito).datos.size)
        assertNull(vm.filtro.value)
    }

    @Test fun errorCambioEstadoYEliminar() {
        every { repo.pedidos } returns datos
        coEvery { repo.refrescar(false) } returns Resultado.Error(AppError.SesionExpirada)
        coEvery { repo.cambiarEstado(10, EstadoPedido.EN_RUTA) } returns Resultado.Exito(Fixtures.pedido)
        coEvery { repo.eliminar(10) } returns Resultado.Error(AppError.SinPermiso)
        val vm = PedidosViewModel(repo)
        vm.refrescar(false)
        assertEquals(UiState.Error(AppError.SesionExpirada.mensaje), vm.estado.value)
        vm.cambiarEstado(Fixtures.pedido, EstadoPedido.EN_RUTA)
        assertEquals("Pedido #10: En ruta", vm.mensaje.value)
        vm.eliminar(Fixtures.pedido)
        assertEquals(AppError.SinPermiso.mensaje, vm.mensaje.value)
        coEvery { repo.eliminar(10) } returns Resultado.Exito(Unit)
        vm.eliminar(Fixtures.pedido)
        assertEquals("Pedido #10 eliminado", vm.mensaje.value)
        coEvery { repo.cambiarEstado(10, EstadoPedido.CANCELADO) } returns Resultado.Error(AppError.Validacion("No permitido"))
        vm.cambiarEstado(Fixtures.pedido, EstadoPedido.CANCELADO)
        assertEquals("No permitido", vm.mensaje.value)
        vm.mensajeMostrado()
        assertNull(vm.mensaje.value)
        assertFalse(vm.refrescando.value)
    }
}

class PedidoFormViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val pedidos = mockk<PedidoRepository>()
    private val clientes = mockk<ClienteRepository>()

    @Test fun crearPedido() {
        every { clientes.clientes } returns flowOf(listOf(Fixtures.cliente))
        coEvery { clientes.refrescar() } returns Resultado.Exito(Unit)
        coEvery { pedidos.guardar(null, 1, "Notebook", 450000.0) } returns Resultado.Exito(Fixtures.pedido)
        val vm = PedidoFormViewModel(pedidos, clientes)
        assertEquals(1, vm.ui.value.clientes.size)
        assertFalse(vm.validar())
        assertEquals(setOf("clienteId", "descripcion", "monto"), vm.ui.value.errores.keys)
        vm.onCliente(1); vm.onDescripcion("Notebook"); vm.onMonto("450.000")
        assertEquals("450000", vm.ui.value.monto)
        assertEquals("Juan Soto", vm.ui.value.clienteSeleccionado?.nombre)
        vm.guardar()
        assertTrue(vm.ui.value.guardado)
    }

    @Test fun editarPedidoYError() {
        every { clientes.clientes } returns flowOf(listOf(Fixtures.cliente))
        coEvery { clientes.refrescar() } returns Resultado.Exito(Unit)
        coEvery { pedidos.obtener(10) } returns Fixtures.pedido
        coEvery { pedidos.guardar(10, 1, "Notebook", 450000.0) } returns Resultado.Error(AppError.Validacion("No se puede editar"))
        val vm = PedidoFormViewModel(pedidos, clientes)
        vm.cargar(10)
        assertEquals("450000", vm.ui.value.monto)
        vm.guardar()
        assertEquals("No se puede editar", vm.ui.value.error)
    }
}

class RegistrarEntregaViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val entregas = mockk<EntregaRepository>()
    private val pedidos = mockk<PedidoRepository>()

    private fun vm() = RegistrarEntregaViewModel(entregas, pedidos).also {
        coEvery { pedidos.obtener(10) } returns Fixtures.pedido
        it.cargar(10)
    }

    @Test fun exigeFotoYGpsParaEntregaExitosa() {
        val vm = vm()
        assertEquals(10L, vm.ui.value.pedido?.id)
        vm.guardar()
        assertEquals(setOf("foto", "ubicacion"), vm.ui.value.errores.keys)
        coVerify(exactly = 0) { entregas.registrar(any(), any(), any(), any(), any(), any()) }
    }

    @Test fun entregaFallidaExigeMotivo() {
        val vm = vm()
        vm.onExitosa(false)
        vm.onUbicacion(-33.4, -70.6)
        assertFalse(vm.validar())
        assertEquals(setOf("observacion"), vm.ui.value.errores.keys)
    }

    @Test fun registroCompleto() {
        coEvery { entregas.registrar(10, true, -33.45, -70.66, "b64", "") } returns Resultado.Exito(Fixtures.entregaDto.let {
            Entrega(it.id, it.pedidoId, it.pedidoDescripcion, it.clienteNombre, it.operadorEmail, true, it.latitud, it.longitud, null, null, null)
        })
        val vm = vm()
        vm.onBuscandoUbicacion()
        assertTrue(vm.ui.value.obteniendoUbicacion)
        vm.onUbicacion(-33.45, -70.66)
        vm.onFoto("b64")
        assertTrue(vm.ui.value.tieneUbicacion)
        vm.guardar()
        assertTrue(vm.ui.value.guardado)
    }

    @Test fun permisosDenegadosYErrores() {
        coEvery { entregas.registrar(any(), any(), any(), any(), any(), any()) } returns Resultado.Error(AppError.Validacion("El pedido ya tiene una entrega"))
        val vm = vm()
        vm.onPermisoDenegado("cámara")
        assertTrue(vm.ui.value.avisoPermiso!!.contains("cámara"))
        vm.onUbicacionNoDisponible("Activa el GPS")
        assertEquals("Activa el GPS", vm.ui.value.avisoPermiso)
        vm.onFoto("b64"); vm.onUbicacion(1.0, 2.0); vm.onObservacion("x".repeat(300))
        assertEquals(255, vm.ui.value.observacion.length)
        vm.guardar()
        assertEquals("El pedido ya tiene una entrega", vm.ui.value.error)
    }
}

class EntregasViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<EntregaRepository>()
    private val entrega = Entrega(5, 10, "Notebook", "Juan", "op@mail.cl", true, 1.0, 2.0, null, null, null)

    @Test fun listarVacioErrorYEliminar() {
        coEvery { repo.listar() } returns Resultado.Exito(emptyList())
        val vm = EntregasViewModel(repo)
        vm.cargar()
        assertEquals(UiState.Vacio, vm.estado.value)
        coEvery { repo.listar() } returns Resultado.Error(AppError.SinConexion)
        vm.cargar()
        assertTrue(vm.estado.value is UiState.Error)
        coEvery { repo.listar() } returns Resultado.Exito(listOf(entrega))
        coEvery { repo.eliminar(5) } returns Resultado.Exito(Unit)
        vm.eliminar(entrega)
        assertTrue(vm.mensaje.value!!.contains("eliminada"))
        assertTrue(vm.estado.value is UiState.Exito)
        coEvery { repo.eliminar(5) } returns Resultado.Error(AppError.SinPermiso)
        vm.eliminar(entrega)
        assertEquals(AppError.SinPermiso.mensaje, vm.mensaje.value)
        vm.mensajeMostrado()
        assertNull(vm.mensaje.value)
    }
}

class IndicadoresViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<IndicadoresRepository>()
    private val datos = MutableStateFlow<List<Indicador>>(emptyList())
    private val uf = Indicador("uf", "UF", "Pesos", 40000.0, "2026-12-15")

    @Test fun cargaExitosa() {
        every { repo.indicadores } returns datos
        coEvery { repo.refrescar() } coAnswers { datos.value = listOf(uf); Resultado.Exito(1) }
        val vm = IndicadoresViewModel(repo)
        assertEquals(UiState.Cargando, vm.estado.value)
        vm.refrescar()
        assertEquals(UiState.Exito(listOf(uf)), vm.estado.value)
        assertNull(vm.error.value)
    }

    @Test fun sinConexionSinCacheMuestraError() {
        every { repo.indicadores } returns datos
        coEvery { repo.refrescar() } returns Resultado.Error(AppError.SinConexion)
        val vm = IndicadoresViewModel(repo)
        vm.refrescar()
        assertEquals(UiState.Error(AppError.SinConexion.mensaje), vm.estado.value)
        assertFalse(vm.refrescando.value)
    }

    @Test fun sinConexionConCacheMuestraDatosYAviso() {
        datos.value = listOf(uf)
        every { repo.indicadores } returns datos
        coEvery { repo.refrescar() } returns Resultado.Error(AppError.SinConexion)
        val vm = IndicadoresViewModel(repo)
        vm.refrescar()
        assertTrue(vm.estado.value is UiState.Exito)
        assertNotNull(vm.error.value)
    }
}

class UsuariosViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<UsuarioRepository>()

    @Test fun listarCambiarRolEliminar() {
        coEvery { repo.listar() } returns Resultado.Exito(listOf(Fixtures.usuario))
        coEvery { repo.cambiarRol(1, Rol.OPERADOR, false) } returns Resultado.Exito(Fixtures.usuario)
        coEvery { repo.eliminar(1) } returns Resultado.Exito(Unit)
        val vm = UsuariosViewModel(repo)
        vm.cargar()
        assertEquals(1, (vm.estado.value as UiState.Exito).datos.size)
        vm.cambiarRol(Fixtures.usuario, Rol.OPERADOR, false)
        assertEquals("Ana Pérez: Operador (desactivado)", vm.mensaje.value)
        vm.eliminar(Fixtures.usuario)
        assertEquals("Usuario ana@mail.cl eliminado", vm.mensaje.value)
        vm.mensajeMostrado()
        assertNull(vm.mensaje.value)
    }

    @Test fun erroresYListaVacia() {
        coEvery { repo.listar() } returns Resultado.Error(AppError.SinPermiso)
        coEvery { repo.cambiarRol(any(), any(), any()) } returns Resultado.Error(AppError.SinPermiso)
        coEvery { repo.eliminar(any()) } returns Resultado.Error(AppError.Validacion("No puede eliminarse"))
        val vm = UsuariosViewModel(repo)
        vm.cargar()
        assertEquals(UiState.Error(AppError.SinPermiso.mensaje), vm.estado.value)
        vm.cambiarRol(Fixtures.usuario, Rol.ADMIN)
        assertEquals(AppError.SinPermiso.mensaje, vm.mensaje.value)
        vm.eliminar(Fixtures.usuario)
        assertEquals("No puede eliminarse", vm.mensaje.value)
        coEvery { repo.listar() } returns Resultado.Exito(emptyList())
        vm.cargar()
        assertEquals(UiState.Vacio, vm.estado.value)
    }

    @Test fun formularioNuevoUsuario() {
        coEvery { repo.listar() } returns Resultado.Exito(listOf(Fixtures.usuario))
        coEvery { repo.crear("Op Uno", "op@mail.cl", "Clave1234", "", Rol.SUPERVISOR) } returns Resultado.Exito(Fixtures.usuario.copy(email = "op@mail.cl"))
        val vm = UsuariosViewModel(repo)
        vm.crear()
        vm.abrirFormulario()
        vm.crear()
        assertEquals(setOf("nombre", "email", "password"), vm.form.value!!.errores.keys)
        vm.editarFormulario { it.copy(nombre = "Op Uno", email = "op@mail.cl", password = "Clave1234", rol = Rol.SUPERVISOR) }
        vm.crear()
        assertNull(vm.form.value)
        assertEquals("Usuario op@mail.cl creado", vm.mensaje.value)
        vm.abrirFormulario(); vm.cerrarFormulario()
        assertNull(vm.form.value)
        coEvery { repo.crear(any(), any(), any(), any(), any()) } returns Resultado.Error(AppError.Validacion("Correo duplicado"))
        vm.abrirFormulario()
        vm.editarFormulario { it.copy(nombre = "Op Uno", email = "op@mail.cl", password = "Clave1234") }
        vm.crear()
        assertEquals("Correo duplicado", vm.mensaje.value)
    }
}
