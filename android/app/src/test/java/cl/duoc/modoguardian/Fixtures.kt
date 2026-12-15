package cl.duoc.modoguardian

import cl.duoc.modoguardian.data.network.dto.*
import cl.duoc.modoguardian.domain.model.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

/** Datos de prueba reutilizables. */
object Fixtures {
    val usuarioDto = UsuarioDto(1, "Ana Pérez", "ana@mail.cl", "912345678", "SUPERVISOR", true)
    val authResponse = AuthResponse("token-123", "Bearer", 480, usuarioDto)
    val usuario = Usuario(1, "Ana Pérez", "ana@mail.cl", "912345678", Rol.SUPERVISOR)
    val clienteDto = ClienteDto(1, "Juan Soto", "12345678-5", "juan@mail.cl", null, "Av. Uno 100")
    val cliente = Cliente(1, "Juan Soto", "12345678-5", "juan@mail.cl", null, "Av. Uno 100")
    val pedidoDto = PedidoDto(10, 1, "Juan Soto", "Av. Uno 100", "Notebook", 450000.0, "PENDIENTE", "ana@mail.cl", "2026-12-15T10:20:30")
    val pedido = Pedido(10, 1, "Juan Soto", "Av. Uno 100", "Notebook", 450000.0, EstadoPedido.PENDIENTE, "ana@mail.cl", "2026-12-15T10:20:30")
    val entregaDto = EntregaDto(5, 10, "Notebook", "Juan Soto", "op@mail.cl", true, -33.45, -70.66, "aGVsbG8=", "Conserje", "2026-12-15T11:00:00")
    val resumenDto = ResumenDto(3, 5, 2, 1, 1, 1, 1)

    fun httpError(codigo: Int, cuerpo: String = "{}"): HttpException =
        HttpException(Response.error<Any>(codigo, cuerpo.toResponseBody("application/json".toMediaType())))
}
