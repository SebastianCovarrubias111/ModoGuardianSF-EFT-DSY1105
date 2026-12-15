package cl.duoc.modoguardian.data.network.dto

import com.google.gson.annotations.SerializedName

// ----------------------------- ms-usuarios -----------------------------
data class LoginRequest(val email: String, val password: String)
data class RegistroRequest(val nombre: String, val email: String, val password: String, val telefono: String?)
data class RecuperarRequest(val email: String)
data class RecuperarResponse(val mensaje: String, val codigo: String?, val expiraEnMinutos: Int)
data class RestablecerRequest(val email: String, val codigo: String, val passwordNueva: String)
data class ActualizarPerfilRequest(val nombre: String, val telefono: String?, val passwordActual: String?, val passwordNueva: String?)
data class CrearUsuarioRequest(val nombre: String, val email: String, val password: String, val telefono: String?, val rol: String)
data class CambiarRolRequest(val rol: String, val activo: Boolean?)
data class MensajeResponse(val mensaje: String)
data class UsuarioDto(val id: Long, val nombre: String, val email: String, val telefono: String?, val rol: String, val activo: Boolean)
data class AuthResponse(val token: String, val tipo: String, val expiraEnMinutos: Long, val usuario: UsuarioDto)

// ---------------------------- ms-operaciones ---------------------------
data class ClienteDto(val id: Long, val nombre: String, val rut: String, val email: String, val telefono: String?, val direccion: String)
data class ClienteRequest(val nombre: String, val rut: String, val email: String, val telefono: String?, val direccion: String)
data class PedidoDto(
    val id: Long, val clienteId: Long, val clienteNombre: String, val clienteDireccion: String,
    val descripcion: String, val monto: Double, val estado: String, val creadoPor: String, val fechaCreacion: String?
)
data class PedidoRequest(val clienteId: Long, val descripcion: String, val monto: Double)
data class EstadoRequest(val estado: String)
data class EntregaDto(
    val id: Long, val pedidoId: Long, val pedidoDescripcion: String, val clienteNombre: String, val operadorEmail: String,
    val exitosa: Boolean, val latitud: Double?, val longitud: Double?, val fotoBase64: String?, val observacion: String?, val fecha: String?
)
data class EntregaRequest(
    val pedidoId: Long, val exitosa: Boolean, val latitud: Double?, val longitud: Double?,
    val fotoBase64: String?, val observacion: String?
)
data class ResumenDto(
    val clientes: Long, val pedidos: Long, val pendientes: Long, val enRuta: Long,
    val entregados: Long, val cancelados: Long, val entregas: Long
)

/** Cuerpo de error común de ambos microservicios. */
data class ErrorDto(val status: Int?, val mensaje: String?, val campos: Map<String, String>?)

// ------------------------- API externa: mindicador.cl -------------------
data class MindicadorResponse(
    val fecha: String?,
    val uf: IndicadorDto?,
    val dolar: IndicadorDto?,
    val euro: IndicadorDto?,
    val utm: IndicadorDto?,
    val ipc: IndicadorDto?,
    @SerializedName("bitcoin") val bitcoin: IndicadorDto?
)
data class IndicadorDto(
    val codigo: String?,
    val nombre: String?,
    @SerializedName("unidad_medida") val unidadMedida: String?,
    val fecha: String?,
    val valor: Double?
)
