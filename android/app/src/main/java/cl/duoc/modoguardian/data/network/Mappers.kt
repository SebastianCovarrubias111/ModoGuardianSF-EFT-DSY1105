package cl.duoc.modoguardian.data.network

import cl.duoc.modoguardian.data.database.entity.ClienteEntity
import cl.duoc.modoguardian.data.database.entity.IndicadorEntity
import cl.duoc.modoguardian.data.database.entity.PedidoEntity
import cl.duoc.modoguardian.data.database.entity.SesionEntity
import cl.duoc.modoguardian.data.network.dto.*
import cl.duoc.modoguardian.domain.model.*

/** Conversión entre capas: DTO (red) <-> Entity (Room) <-> Modelo de dominio. */

fun UsuarioDto.aDominio() = Usuario(id, nombre, email, telefono, Rol.desde(rol), activo)

fun AuthResponse.aSesionEntity(ahora: Long) = SesionEntity(
    token = token, usuarioId = usuario.id, nombre = usuario.nombre, email = usuario.email,
    telefono = usuario.telefono, rol = usuario.rol, iniciadaEn = ahora
)

fun SesionEntity.aDominio() = Sesion(token, Usuario(usuarioId, nombre, email, telefono, Rol.desde(rol)))

fun ClienteDto.aEntity() = ClienteEntity(id, nombre, rut, email, telefono, direccion)
fun ClienteEntity.aDominio() = Cliente(id, nombre, rut, email, telefono, direccion)

fun PedidoDto.aEntity() = PedidoEntity(id, clienteId, clienteNombre, clienteDireccion, descripcion, monto, estado, creadoPor, fechaCreacion)
fun PedidoEntity.aDominio() = Pedido(id, clienteId, clienteNombre, clienteDireccion, descripcion, monto, EstadoPedido.desde(estado), creadoPor, fecha)
fun PedidoDto.aDominio() = aEntity().aDominio()

fun EntregaDto.aDominio() = Entrega(id, pedidoId, pedidoDescripcion, clienteNombre, operadorEmail, exitosa, latitud, longitud, fotoBase64, observacion, fecha)

fun ResumenDto.aDominio() = Resumen(clientes, pedidos, pendientes, enRuta, entregados, cancelados, entregas)

fun IndicadorEntity.aDominio() = Indicador(codigo, nombre, unidad, valor, fecha)

/** Toma solo los indicadores con datos válidos (la API puede omitir alguno). */
fun MindicadorResponse.aEntities(ahora: Long): List<IndicadorEntity> =
    listOfNotNull(uf, dolar, euro, utm, ipc, bitcoin)
        .filter { it.codigo != null && it.valor != null }
        .map {
            IndicadorEntity(
                codigo = it.codigo!!, nombre = it.nombre ?: it.codigo, unidad = it.unidadMedida ?: "",
                valor = it.valor!!, fecha = it.fecha?.take(10) ?: "", actualizadoEn = ahora
            )
        }
