package cl.duoc.modoguardian.domain.model

/** Modelos de dominio: lo que usa la UI, independiente de Room y de Retrofit. */

data class Usuario(
    val id: Long,
    val nombre: String,
    val email: String,
    val telefono: String?,
    val rol: Rol,
    val activo: Boolean = true
)

data class Sesion(val token: String, val usuario: Usuario)

data class Cliente(
    val id: Long,
    val nombre: String,
    val rut: String,
    val email: String,
    val telefono: String?,
    val direccion: String
)

enum class EstadoPedido(val etiqueta: String) {
    PENDIENTE("Pendiente"), EN_RUTA("En ruta"), ENTREGADO("Entregado"), CANCELADO("Cancelado");

    /** Estados a los que puede avanzar (misma regla que el backend). */
    fun siguientes(): List<EstadoPedido> = when (this) {
        PENDIENTE -> listOf(EN_RUTA, CANCELADO)
        EN_RUTA -> listOf(PENDIENTE, CANCELADO)
        ENTREGADO, CANCELADO -> emptyList()
    }

    val esFinal: Boolean get() = this == ENTREGADO || this == CANCELADO

    companion object {
        fun desde(valor: String?): EstadoPedido = entries.firstOrNull { it.name == valor } ?: PENDIENTE
    }
}

data class Pedido(
    val id: Long,
    val clienteId: Long,
    val clienteNombre: String,
    val clienteDireccion: String,
    val descripcion: String,
    val monto: Double,
    val estado: EstadoPedido,
    val creadoPor: String,
    val fecha: String?
)

data class Entrega(
    val id: Long,
    val pedidoId: Long,
    val pedidoDescripcion: String,
    val clienteNombre: String,
    val operadorEmail: String,
    val exitosa: Boolean,
    val latitud: Double?,
    val longitud: Double?,
    val fotoBase64: String?,
    val observacion: String?,
    val fecha: String?
) {
    val tieneUbicacion: Boolean get() = latitud != null && longitud != null
}

data class Resumen(
    val clientes: Long, val pedidos: Long, val pendientes: Long, val enRuta: Long,
    val entregados: Long, val cancelados: Long, val entregas: Long
)

/** Indicador económico de la API externa mindicador.cl */
data class Indicador(
    val codigo: String,
    val nombre: String,
    val unidad: String,
    val valor: Double,
    val fecha: String
)
