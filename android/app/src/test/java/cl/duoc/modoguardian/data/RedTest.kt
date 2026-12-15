package cl.duoc.modoguardian.data

import cl.duoc.modoguardian.Fixtures
import cl.duoc.modoguardian.data.network.*
import cl.duoc.modoguardian.data.network.api.MindicadorApi
import cl.duoc.modoguardian.data.network.api.UsuariosApi
import cl.duoc.modoguardian.data.network.dto.IndicadorDto
import cl.duoc.modoguardian.data.network.dto.LoginRequest
import cl.duoc.modoguardian.data.network.dto.MindicadorResponse
import cl.duoc.modoguardian.domain.model.EstadoPedido
import cl.duoc.modoguardian.domain.model.Rol
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/** Prueba Retrofit + interceptor JWT contra un servidor HTTP simulado (MockWebServer). */
class RedTest {

    private lateinit var server: MockWebServer

    @Before fun setUp() { server = MockWebServer().apply { start() } }
    @After fun tearDown() = server.shutdown()

    @Test fun loginEnviaJsonYRecibeToken() = runTest {
        server.enqueue(MockResponse().setBody(
            """{"token":"abc","tipo":"Bearer","expiraEnMinutos":480,"usuario":{"id":1,"nombre":"Ana","email":"ana@mail.cl","telefono":null,"rol":"ADMIN","activo":true}}"""))
        val holder = TokenHolder()
        val api = RetrofitProvider.backend(server.url("/").toString(), holder, debug = true).create(UsuariosApi::class.java)
        val r = api.login(LoginRequest("ana@mail.cl", "Clave1234"))
        assertEquals("abc", r.token)
        val req = server.takeRequest()
        assertEquals("/api/auth/login", req.path)
        assertNull(req.getHeader("Authorization"))
        assertTrue(req.body.readUtf8().contains("\"email\":\"ana@mail.cl\""))
    }

    @Test fun interceptorAgregaBearerCuandoHayToken() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":1,"nombre":"Ana","email":"a@a.cl","telefono":null,"rol":"CLIENTE","activo":true}"""))
        val holder = TokenHolder().apply { token = "jwt-xyz" }
        val api = RetrofitProvider.backend(server.url("/").toString(), holder, debug = false).create(UsuariosApi::class.java)
        api.miPerfil()
        assertEquals("Bearer jwt-xyz", server.takeRequest().getHeader("Authorization"))
    }

    @Test fun apiExternaParseaMindicador() = runTest {
        server.enqueue(MockResponse().setBody(
            """{"fecha":"2026-12-15T03:00:00.000Z","uf":{"codigo":"uf","nombre":"Unidad de fomento (UF)","unidad_medida":"Pesos","fecha":"2026-12-15T03:00:00.000Z","valor":40123.45},
               "dolar":{"codigo":"dolar","nombre":"Dólar observado","unidad_medida":"Pesos","fecha":"2026-12-15T03:00:00.000Z","valor":950.1}}"""))
        val api = RetrofitProvider.externo(server.url("/").toString(), debug = false).create(MindicadorApi::class.java)
        val entidades = api.indicadores().aEntities(1L)
        assertEquals(2, entidades.size)
        assertEquals("2026-12-15", entidades.first { it.codigo == "uf" }.fecha)
        assertEquals("/api", server.takeRequest().path)
    }

    @Test fun mappersEntreCapas() {
        val sesion = Fixtures.authResponse.aSesionEntity(99L)
        assertEquals("token-123", sesion.token)
        assertEquals(Rol.SUPERVISOR, sesion.aDominio().usuario.rol)
        assertEquals(Fixtures.cliente, Fixtures.clienteDto.aEntity().aDominio())
        assertEquals(EstadoPedido.PENDIENTE, Fixtures.pedidoDto.aDominio().estado)
        assertEquals(-33.45, Fixtures.entregaDto.aDominio().latitud!!, 0.0)
        assertEquals(5, Fixtures.resumenDto.aDominio().pedidos)
        assertEquals("ana@mail.cl", Fixtures.usuarioDto.aDominio().email)
    }

    @Test fun indicadoresInvalidosSeDescartan() {
        val r = MindicadorResponse("f", IndicadorDto("uf", null, null, null, 1.0), IndicadorDto(null, "x", "Pesos", null, 2.0),
            null, null, IndicadorDto("ipc", "IPC", "Porcentaje", "2026-11-01T00:00:00", null), null)
        val e = r.aEntities(0)
        assertEquals(1, e.size)
        assertEquals("uf", e[0].nombre)
        assertEquals("", e[0].fecha)
        assertEquals("uf", e[0].aDominio().codigo)
    }
}
