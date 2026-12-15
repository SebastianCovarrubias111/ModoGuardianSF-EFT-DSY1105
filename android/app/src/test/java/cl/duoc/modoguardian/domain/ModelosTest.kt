package cl.duoc.modoguardian.domain

import cl.duoc.modoguardian.Fixtures
import cl.duoc.modoguardian.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class ModelosTest {

    @Test fun cadaRolTienePrivilegiosDiferentes() {
        assertTrue(Rol.ADMIN.puede(Permiso.GESTIONAR_USUARIOS))
        assertTrue(Rol.ADMIN.puede(Permiso.ELIMINAR_REGISTROS))
        assertFalse(Rol.ADMIN.puede(Permiso.VER_MIS_PEDIDOS))
        assertTrue(Rol.SUPERVISOR.puede(Permiso.GESTIONAR_CLIENTES))
        assertTrue(Rol.SUPERVISOR.puede(Permiso.VER_USUARIOS))
        assertFalse(Rol.SUPERVISOR.puede(Permiso.GESTIONAR_USUARIOS))
        assertFalse(Rol.SUPERVISOR.puede(Permiso.ELIMINAR_REGISTROS))
        assertTrue(Rol.OPERADOR.puede(Permiso.REGISTRAR_ENTREGA))
        assertFalse(Rol.OPERADOR.puede(Permiso.GESTIONAR_CLIENTES))
        assertEquals(setOf(Permiso.VER_MIS_PEDIDOS), Rol.CLIENTE.permisos)
        assertEquals(4, Rol.entries.map { it.permisos }.distinct().size)
    }

    @Test fun rolDesdeTexto() {
        assertEquals(Rol.ADMIN, Rol.desde("admin"))
        assertEquals(Rol.CLIENTE, Rol.desde("desconocido"))
        assertEquals(Rol.CLIENTE, Rol.desde(null))
        assertEquals("Operador", Rol.OPERADOR.etiqueta)
    }

    @Test fun transicionesDeEstado() {
        assertEquals(listOf(EstadoPedido.EN_RUTA, EstadoPedido.CANCELADO), EstadoPedido.PENDIENTE.siguientes())
        assertEquals(listOf(EstadoPedido.PENDIENTE, EstadoPedido.CANCELADO), EstadoPedido.EN_RUTA.siguientes())
        assertTrue(EstadoPedido.ENTREGADO.siguientes().isEmpty())
        assertTrue(EstadoPedido.CANCELADO.esFinal)
        assertFalse(EstadoPedido.PENDIENTE.esFinal)
        assertEquals(EstadoPedido.EN_RUTA, EstadoPedido.desde("EN_RUTA"))
        assertEquals(EstadoPedido.PENDIENTE, EstadoPedido.desde("xx"))
    }

    @Test fun erroresPolimorficosTienenMensaje() {
        val errores: List<AppError> = listOf(AppError.SinConexion, AppError.SesionExpirada, AppError.SinPermiso,
            AppError.NoEncontrado(), AppError.Validacion("v"), AppError.Servidor(500, "s"), AppError.Desconocido())
        errores.forEach { assertTrue(it.mensaje.isNotBlank()) }
    }

    @Test fun mapDeResultado() {
        val r: Resultado<Int> = Resultado.Exito(2)
        assertEquals(Resultado.Exito(4), r.map { it * 2 })
        val e: Resultado<Int> = Resultado.Error(AppError.SinConexion)
        assertEquals(e, e.map { it * 2 })
    }

    @Test fun entregaTieneUbicacion() {
        val e = Entrega(1, 1, "d", "c", "o", true, -33.0, -70.0, null, null, null)
        assertTrue(e.tieneUbicacion)
        assertFalse(e.copy(latitud = null).tieneUbicacion)
        assertEquals("Juan Soto", Fixtures.cliente.nombre)
    }
}
