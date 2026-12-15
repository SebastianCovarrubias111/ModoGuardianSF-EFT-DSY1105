package cl.duoc.modoguardian.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Sesión activa (una sola fila, id = 1). Permite mantener la sesión al cerrar la app. */
@Entity(tableName = "sesion")
data class SesionEntity(
    @PrimaryKey val id: Int = 1,
    val token: String,
    val usuarioId: Long,
    val nombre: String,
    val email: String,
    val telefono: String?,
    val rol: String,
    val iniciadaEn: Long
)

/** Caché local de clientes del backend (lectura sin conexión). */
@Entity(tableName = "clientes")
data class ClienteEntity(
    @PrimaryKey val id: Long,
    val nombre: String,
    val rut: String,
    val email: String,
    val telefono: String?,
    val direccion: String
)

/** Caché local de pedidos del backend. */
@Entity(tableName = "pedidos")
data class PedidoEntity(
    @PrimaryKey val id: Long,
    val clienteId: Long,
    val clienteNombre: String,
    val clienteDireccion: String,
    val descripcion: String,
    val monto: Double,
    val estado: String,
    val creadoPor: String,
    val fecha: String?
)

/** Caché de indicadores de la API externa (separada de los datos del backend propio). */
@Entity(tableName = "indicadores")
data class IndicadorEntity(
    @PrimaryKey val codigo: String,
    val nombre: String,
    val unidad: String,
    val valor: Double,
    val fecha: String,
    val actualizadoEn: Long
)
