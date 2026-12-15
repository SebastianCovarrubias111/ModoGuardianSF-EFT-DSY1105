package cl.duoc.modoguardian.repository

import cl.duoc.modoguardian.data.database.dao.PedidoDao
import cl.duoc.modoguardian.data.network.aDominio
import cl.duoc.modoguardian.data.network.api.OperacionesApi
import cl.duoc.modoguardian.data.network.dto.EntregaRequest
import cl.duoc.modoguardian.domain.model.Entrega
import cl.duoc.modoguardian.domain.model.EstadoPedido
import cl.duoc.modoguardian.domain.model.Resultado
import cl.duoc.modoguardian.domain.model.Resumen

/** Entregas (con foto y GPS) y resumen del panel. Las entregas no se guardan en Room por el peso de las fotos. */
class EntregaRepository(
    private val api: OperacionesApi,
    private val pedidoDao: PedidoDao
) : BaseRepository() {

    suspend fun listar(): Resultado<List<Entrega>> = llamar { api.entregas().map { it.aDominio() } }

    suspend fun registrar(
        pedidoId: Long, exitosa: Boolean, latitud: Double?, longitud: Double?, fotoBase64: String?, observacion: String
    ): Resultado<Entrega> = llamar {
        val dto = api.registrarEntrega(EntregaRequest(pedidoId, exitosa, latitud, longitud, fotoBase64, observacion.trim().ifBlank { null }))
        // Mantiene coherente la caché local del pedido
        pedidoDao.obtener(pedidoId)?.let {
            pedidoDao.guardar(it.copy(estado = if (exitosa) EstadoPedido.ENTREGADO.name else EstadoPedido.PENDIENTE.name))
        }
        dto.aDominio()
    }

    suspend fun eliminar(id: Long): Resultado<Unit> = llamar { verificar(api.eliminarEntrega(id)) }

    suspend fun resumen(): Resultado<Resumen> = llamar { api.resumen().aDominio() }
}
