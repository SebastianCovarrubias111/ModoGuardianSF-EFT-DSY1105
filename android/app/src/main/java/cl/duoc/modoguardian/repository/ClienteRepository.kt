package cl.duoc.modoguardian.repository

import cl.duoc.modoguardian.data.database.dao.ClienteDao
import cl.duoc.modoguardian.data.network.aDominio
import cl.duoc.modoguardian.data.network.aEntity
import cl.duoc.modoguardian.data.network.api.OperacionesApi
import cl.duoc.modoguardian.data.network.dto.ClienteRequest
import cl.duoc.modoguardian.domain.model.Cliente
import cl.duoc.modoguardian.domain.model.Resultado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Patrón "offline-first": la UI observa Room; el servidor es la fuente de verdad
 * y cada operación exitosa actualiza la caché local.
 */
class ClienteRepository(
    private val api: OperacionesApi,
    private val dao: ClienteDao
) : BaseRepository() {

    val clientes: Flow<List<Cliente>> = dao.observarTodos().map { lista -> lista.map { it.aDominio() } }

    suspend fun refrescar(): Resultado<Unit> = llamar {
        dao.reemplazar(api.clientes().map { it.aEntity() })
    }

    suspend fun obtener(id: Long): Cliente? = dao.obtener(id)?.aDominio()

    suspend fun guardar(id: Long?, nombre: String, rut: String, email: String, telefono: String, direccion: String): Resultado<Cliente> = llamar {
        val req = ClienteRequest(nombre.trim(), rut.trim().uppercase(), email.trim(), telefono.trim().ifBlank { null }, direccion.trim())
        val dto = if (id == null) api.crearCliente(req) else api.actualizarCliente(id, req)
        val entity = dto.aEntity()
        dao.guardar(entity)
        entity.aDominio()
    }

    suspend fun eliminar(id: Long): Resultado<Unit> = llamar {
        verificar(api.eliminarCliente(id))
        dao.eliminar(id)
    }
}
