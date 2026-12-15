package cl.duoc.modoguardian.repository

import cl.duoc.modoguardian.data.database.dao.PedidoDao
import cl.duoc.modoguardian.data.network.aDominio
import cl.duoc.modoguardian.data.network.aEntity
import cl.duoc.modoguardian.data.network.api.OperacionesApi
import cl.duoc.modoguardian.data.network.dto.EstadoRequest
import cl.duoc.modoguardian.data.network.dto.PedidoRequest
import cl.duoc.modoguardian.domain.model.EstadoPedido
import cl.duoc.modoguardian.domain.model.Pedido
import cl.duoc.modoguardian.domain.model.Resultado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PedidoRepository(
    private val api: OperacionesApi,
    private val dao: PedidoDao
) : BaseRepository() {

    val pedidos: Flow<List<Pedido>> = dao.observarTodos().map { lista -> lista.map { it.aDominio() } }

    /** El CLIENTE solo descarga sus pedidos; el resto de roles descarga todos. */
    suspend fun refrescar(soloMios: Boolean): Resultado<Unit> = llamar {
        val lista = if (soloMios) api.misPedidos() else api.pedidos()
        dao.reemplazar(lista.map { it.aEntity() })
    }

    suspend fun obtener(id: Long): Pedido? = dao.obtener(id)?.aDominio()

    suspend fun guardar(id: Long?, clienteId: Long, descripcion: String, monto: Double): Resultado<Pedido> = llamar {
        val req = PedidoRequest(clienteId, descripcion.trim(), monto)
        val dto = if (id == null) api.crearPedido(req) else api.actualizarPedido(id, req)
        dao.guardar(dto.aEntity())
        dto.aDominio()
    }

    suspend fun cambiarEstado(id: Long, estado: EstadoPedido): Resultado<Pedido> = llamar {
        val dto = api.cambiarEstado(id, EstadoRequest(estado.name))
        dao.guardar(dto.aEntity())
        dto.aDominio()
    }

    suspend fun eliminar(id: Long): Resultado<Unit> = llamar {
        verificar(api.eliminarPedido(id))
        dao.eliminar(id)
    }
}
