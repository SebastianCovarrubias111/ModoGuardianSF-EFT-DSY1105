package cl.duoc.modoguardian.repository

import cl.duoc.modoguardian.Fixtures
import cl.duoc.modoguardian.data.database.dao.*
import cl.duoc.modoguardian.data.database.entity.IndicadorEntity
import cl.duoc.modoguardian.data.database.entity.PedidoEntity
import cl.duoc.modoguardian.data.network.TokenHolder
import cl.duoc.modoguardian.data.network.aEntity
import cl.duoc.modoguardian.data.network.aSesionEntity
import cl.duoc.modoguardian.data.network.api.MindicadorApi
import cl.duoc.modoguardian.data.network.api.OperacionesApi
import cl.duoc.modoguardian.data.network.api.UsuariosApi
import cl.duoc.modoguardian.data.network.dto.*
import cl.duoc.modoguardian.domain.model.*
import io.mockk.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class BaseRepositoryTest {
    private val repo = object : BaseRepository() {
        suspend fun <T> ejecutar(b: suspend () -> T) = llamar(b)
    }

    @Test fun traduceCodigosHttpAErrores() {
        assertEquals(mapOf("email" to "malo"),
            (repo.errorHttp(400, """{"mensaje":"Datos inválidos","campos":{"email":"malo"}}""") as AppError.Validacion).campos)
        assertEquals(AppError.SesionExpirada, repo.errorHttp(401, """{"mensaje":"Debe iniciar sesión"}"""))
        assertEquals(AppError.Servidor(401, "Correo o contraseña incorrectos"),
            repo.errorHttp(401, """{"mensaje":"Correo o contraseña incorrectos"}"""))
        assertEquals(AppError.SinPermiso, repo.errorHttp(403, null))
        assertEquals("No existe", repo.errorHttp(404, """{"mensaje":"No existe"}""").mensaje)
        assertTrue(repo.errorHttp(409, """{"mensaje":"Duplicado"}""") is AppError.Validacion)
        assertEquals(AppError.Servidor(500, "Error del servidor (500)"), repo.errorHttp(500, "<html>no json"))
    }

    @Test fun capturaExcepciones() = runTest {
        assertEquals(Resultado.Exito(1), repo.ejecutar { 1 })
        assertEquals(Resultado.Error(AppError.SinConexion), repo.ejecutar { throw IOException("sin red") })
        assertEquals(AppError.SinPermiso, (repo.ejecutar { throw Fixtures.httpError(403) } as Resultado.Error).error)
        assertTrue((repo.ejecutar { throw IllegalStateException("x") } as Resultado.Error).error is AppError.Desconocido)
    }
}

class AuthRepositoryTest {
    private val api = mockk<UsuariosApi>()
    private val dao = mockk<SesionDao>(relaxed = true)
    private val holder = TokenHolder()
    private val repo = AuthRepository(api, dao, holder) { 1000L }

    @Test fun loginGuardaSesionEnRoomYToken() = runTest {
        coEvery { api.login(LoginRequest("ana@mail.cl", "Clave1234")) } returns Fixtures.authResponse
        val r = repo.login(" ana@mail.cl ", "Clave1234")
        assertEquals(Rol.SUPERVISOR, (r as Resultado.Exito).datos.rol)
        assertEquals("token-123", holder.token)
        coVerify { dao.guardar(Fixtures.authResponse.aSesionEntity(1000L)) }
    }

    @Test fun loginFallidoDevuelveMensajeDelServidor() = runTest {
        coEvery { api.login(any()) } throws Fixtures.httpError(401, """{"mensaje":"Correo o contraseña incorrectos"}""")
        val r = repo.login("ana@mail.cl", "x") as Resultado.Error
        assertEquals("Correo o contraseña incorrectos", r.error.mensaje)
        assertNull(holder.token)
    }

    @Test fun registroConTelefonoVacioEnviaNull() = runTest {
        coEvery { api.registro(RegistroRequest("Ana", "ana@mail.cl", "Clave1234", null)) } returns Fixtures.authResponse
        assertTrue(repo.registrar("Ana ", "ana@mail.cl", "Clave1234", " ") is Resultado.Exito)
    }

    @Test fun recuperacionYRestablecimiento() = runTest {
        coEvery { api.recuperar(RecuperarRequest("ana@mail.cl")) } returns RecuperarResponse("ok", "123456", 15)
        coEvery { api.restablecer(RestablecerRequest("ana@mail.cl", "123456", "Nueva1234")) } returns MensajeResponse("Listo")
        assertEquals("123456", (repo.solicitarRecuperacion("ana@mail.cl") as Resultado.Exito).datos.codigo)
        assertEquals(Resultado.Exito("Listo"), repo.restablecer("ana@mail.cl", "123456", "Nueva1234"))
    }

    @Test fun actualizarPerfilRefrescaSesionLocal() = runTest {
        val guardada = Fixtures.authResponse.aSesionEntity(1)
        coEvery { dao.obtener() } returns guardada
        coEvery { api.actualizarPerfil(ActualizarPerfilRequest("Ana M", null, null, null)) } returns Fixtures.usuarioDto.copy(nombre = "Ana M", telefono = null)
        val r = repo.actualizarPerfil("Ana M", "", "", "")
        assertEquals("Ana M", (r as Resultado.Exito).datos.nombre)
        coVerify { dao.guardar(guardada.copy(nombre = "Ana M", telefono = null)) }
    }

    @Test fun restaurarYCerrarSesion() = runTest {
        coEvery { dao.obtener() } returns Fixtures.authResponse.aSesionEntity(1)
        every { dao.observar() } returns flowOf(Fixtures.authResponse.aSesionEntity(1))
        assertEquals("ana@mail.cl", repo.restaurarSesion()?.usuario?.email)
        assertEquals("token-123", holder.token)
        assertEquals("token-123", AuthRepository(api, dao, holder).sesion.first()?.token)
        repo.cerrarSesion()
        assertNull(holder.token)
        coVerify { dao.borrar() }
    }
}

class ClienteRepositoryTest {
    private val api = mockk<OperacionesApi>()
    private val dao = mockk<ClienteDao>(relaxed = true)
    private val repo = ClienteRepository(api, dao)

    @Test fun refrescarReemplazaCacheLocal() = runTest {
        coEvery { api.clientes() } returns listOf(Fixtures.clienteDto)
        assertTrue(repo.refrescar() is Resultado.Exito)
        coVerify { dao.reemplazar(listOf(Fixtures.clienteDto.aEntity())) }
    }

    @Test fun refrescarSinRedNoBorraCache() = runTest {
        coEvery { api.clientes() } throws IOException()
        assertEquals(Resultado.Error(AppError.SinConexion), repo.refrescar())
        coVerify(exactly = 0) { dao.reemplazar(any()) }
    }

    @Test fun crearYEditar() = runTest {
        coEvery { api.crearCliente(ClienteRequest("Juan Soto", "12345678-5", "juan@mail.cl", null, "Av. Uno 100")) } returns Fixtures.clienteDto
        coEvery { api.actualizarCliente(1, any()) } returns Fixtures.clienteDto
        assertEquals(Fixtures.cliente, (repo.guardar(null, " Juan Soto", "12345678-5", "juan@mail.cl", "", "Av. Uno 100") as Resultado.Exito).datos)
        assertTrue(repo.guardar(1, "Juan Soto", "12345678-5", "juan@mail.cl", "", "Av. Uno 100") is Resultado.Exito)
        coVerify(exactly = 2) { dao.guardar(Fixtures.clienteDto.aEntity()) }
    }

    @Test fun eliminarConConflicto() = runTest {
        coEvery { api.eliminarCliente(1) } returns Response.success(Unit)
        assertTrue(repo.eliminar(1) is Resultado.Exito)
        coVerify { dao.eliminar(1) }
        coEvery { api.eliminarCliente(2) } returns Response.error(409, okhttp3.ResponseBody.create(null, """{"mensaje":"Tiene pedidos"}"""))
        assertEquals("Tiene pedidos", (repo.eliminar(2) as Resultado.Error).error.mensaje)
    }

    @Test fun obtenerYObservar() = runTest {
        coEvery { dao.obtener(1) } returns Fixtures.clienteDto.aEntity()
        every { dao.observarTodos() } returns flowOf(listOf(Fixtures.clienteDto.aEntity()))
        assertEquals(Fixtures.cliente, repo.obtener(1))
        assertEquals(listOf(Fixtures.cliente), ClienteRepository(api, dao).clientes.first())
    }
}

class PedidoRepositoryTest {
    private val api = mockk<OperacionesApi>()
    private val dao = mockk<PedidoDao>(relaxed = true)
    private val repo = PedidoRepository(api, dao)

    @Test fun clienteDescargaSoloSusPedidos() = runTest {
        coEvery { api.misPedidos() } returns listOf(Fixtures.pedidoDto)
        coEvery { api.pedidos() } returns emptyList()
        repo.refrescar(soloMios = true)
        coVerify { api.misPedidos() }
        coVerify(exactly = 0) { api.pedidos() }
        repo.refrescar(soloMios = false)
        coVerify { api.pedidos() }
    }

    @Test fun guardarCambiarEstadoEliminar() = runTest {
        coEvery { api.crearPedido(PedidoRequest(1, "Notebook", 450000.0)) } returns Fixtures.pedidoDto
        coEvery { api.actualizarPedido(10, any()) } returns Fixtures.pedidoDto
        coEvery { api.cambiarEstado(10, EstadoRequest("EN_RUTA")) } returns Fixtures.pedidoDto.copy(estado = "EN_RUTA")
        coEvery { api.eliminarPedido(10) } returns Response.success(Unit)
        assertEquals(Fixtures.pedido, (repo.guardar(null, 1, " Notebook ", 450000.0) as Resultado.Exito).datos)
        assertTrue(repo.guardar(10, 1, "Notebook", 450000.0) is Resultado.Exito)
        assertEquals(EstadoPedido.EN_RUTA, (repo.cambiarEstado(10, EstadoPedido.EN_RUTA) as Resultado.Exito).datos.estado)
        assertTrue(repo.eliminar(10) is Resultado.Exito)
        coVerify { dao.eliminar(10) }
    }

    @Test fun observarYObtener() = runTest {
        every { dao.observarTodos() } returns flowOf(listOf(Fixtures.pedidoDto.aEntity()))
        coEvery { dao.obtener(10) } returns Fixtures.pedidoDto.aEntity()
        assertEquals(listOf(Fixtures.pedido), PedidoRepository(api, dao).pedidos.first())
        assertEquals(Fixtures.pedido, repo.obtener(10))
    }
}

class EntregaRepositoryTest {
    private val api = mockk<OperacionesApi>()
    private val pedidoDao = mockk<PedidoDao>(relaxed = true)
    private val repo = EntregaRepository(api, pedidoDao)

    @Test fun registrarActualizaPedidoLocal() = runTest {
        val entity: PedidoEntity = Fixtures.pedidoDto.aEntity()
        coEvery { pedidoDao.obtener(10) } returns entity
        coEvery { api.registrarEntrega(EntregaRequest(10, true, -33.45, -70.66, "aGVsbG8=", null)) } returns Fixtures.entregaDto
        val r = repo.registrar(10, true, -33.45, -70.66, "aGVsbG8=", " ")
        assertEquals(5L, (r as Resultado.Exito).datos.id)
        coVerify { pedidoDao.guardar(entity.copy(estado = "ENTREGADO")) }
    }

    @Test fun entregaFallidaDejaPedidoPendiente() = runTest {
        val entity = Fixtures.pedidoDto.aEntity().copy(estado = "EN_RUTA")
        coEvery { pedidoDao.obtener(10) } returns entity
        coEvery { api.registrarEntrega(any()) } returns Fixtures.entregaDto.copy(exitosa = false)
        repo.registrar(10, false, null, null, null, "No había nadie")
        coVerify { pedidoDao.guardar(entity.copy(estado = "PENDIENTE")) }
    }

    @Test fun listarEliminarResumen() = runTest {
        coEvery { api.entregas() } returns listOf(Fixtures.entregaDto)
        coEvery { api.eliminarEntrega(5) } returns Response.success(Unit)
        coEvery { api.resumen() } returns Fixtures.resumenDto
        assertEquals(1, (repo.listar() as Resultado.Exito).datos.size)
        assertTrue(repo.eliminar(5) is Resultado.Exito)
        assertEquals(1L, (repo.resumen() as Resultado.Exito).datos.entregados)
    }
}

class IndicadoresRepositoryTest {
    private val api = mockk<MindicadorApi>()
    private val dao = mockk<IndicadorDao>(relaxed = true)
    private val repo = IndicadoresRepository(api, dao) { 5L }

    @Test fun guardaIndicadoresValidos() = runTest {
        coEvery { api.indicadores() } returns MindicadorResponse("f", IndicadorDto("uf", "UF", "Pesos", "2026-12-15T00:00", 40000.0), null, null, null, null, null)
        assertEquals(Resultado.Exito(1), repo.refrescar())
        coVerify { dao.guardarTodos(listOf(IndicadorEntity("uf", "UF", "Pesos", 40000.0, "2026-12-15", 5L))) }
    }

    @Test fun respuestaVaciaEsError() = runTest {
        coEvery { api.indicadores() } returns MindicadorResponse(null, null, null, null, null, null, null)
        assertTrue(repo.refrescar() is Resultado.Error)
    }

    @Test fun sinConexion() = runTest {
        coEvery { api.indicadores() } throws IOException()
        assertEquals(Resultado.Error(AppError.SinConexion), repo.refrescar())
        coVerify(exactly = 0) { dao.guardarTodos(any()) }
    }

    @Test fun observaCache() = runTest {
        every { dao.observarTodos() } returns flowOf(listOf(IndicadorEntity("uf", "UF", "Pesos", 1.0, "f", 1)))
        assertEquals("UF", IndicadoresRepository(api, dao).indicadores.first().single().nombre)
    }
}

class UsuarioRepositoryTest {
    private val api = mockk<UsuariosApi>()
    private val repo = UsuarioRepository(api)

    @Test fun crudDeUsuarios() = runTest {
        coEvery { api.listar() } returns listOf(Fixtures.usuarioDto)
        coEvery { api.crear(CrearUsuarioRequest("Op", "op@mail.cl", "Clave1234", null, "OPERADOR")) } returns Fixtures.usuarioDto.copy(rol = "OPERADOR")
        coEvery { api.cambiarRol(1, CambiarRolRequest("ADMIN", false)) } returns Fixtures.usuarioDto.copy(rol = "ADMIN", activo = false)
        coEvery { api.eliminar(1) } returns Response.success(Unit)
        assertEquals(1, (repo.listar() as Resultado.Exito).datos.size)
        assertEquals(Rol.OPERADOR, (repo.crear("Op", "op@mail.cl", "Clave1234", "", Rol.OPERADOR) as Resultado.Exito).datos.rol)
        assertFalse((repo.cambiarRol(1, Rol.ADMIN, false) as Resultado.Exito).datos.activo)
        assertTrue(repo.eliminar(1) is Resultado.Exito)
    }

    @Test fun sinPermiso() = runTest {
        coEvery { api.listar() } throws Fixtures.httpError(403)
        assertEquals(Resultado.Error(AppError.SinPermiso), repo.listar())
    }
}
