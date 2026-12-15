package cl.duoc.modoguardian.data.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import cl.duoc.modoguardian.data.database.entity.ClienteEntity
import cl.duoc.modoguardian.data.database.entity.IndicadorEntity
import cl.duoc.modoguardian.data.database.entity.PedidoEntity
import cl.duoc.modoguardian.data.database.entity.SesionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SesionDao {
    @Query("SELECT * FROM sesion WHERE id = 1")
    fun observar(): Flow<SesionEntity?>

    @Query("SELECT * FROM sesion WHERE id = 1")
    suspend fun obtener(): SesionEntity?

    @Upsert
    suspend fun guardar(sesion: SesionEntity)

    @Query("DELETE FROM sesion")
    suspend fun borrar()
}

@Dao
interface ClienteDao {
    @Query("SELECT * FROM clientes ORDER BY nombre")
    fun observarTodos(): Flow<List<ClienteEntity>>

    @Query("SELECT * FROM clientes WHERE id = :id")
    suspend fun obtener(id: Long): ClienteEntity?

    @Upsert
    suspend fun guardar(cliente: ClienteEntity)

    @Query("DELETE FROM clientes WHERE id = :id")
    suspend fun eliminar(id: Long)

    @Query("DELETE FROM clientes")
    suspend fun borrarTodos()

    @Upsert
    suspend fun guardarTodos(clientes: List<ClienteEntity>)

    /** Reemplaza la caché completa en una sola transacción. */
    @Transaction
    suspend fun reemplazar(clientes: List<ClienteEntity>) {
        borrarTodos()
        guardarTodos(clientes)
    }
}

@Dao
interface PedidoDao {
    @Query("SELECT * FROM pedidos ORDER BY id DESC")
    fun observarTodos(): Flow<List<PedidoEntity>>

    @Query("SELECT * FROM pedidos WHERE id = :id")
    suspend fun obtener(id: Long): PedidoEntity?

    @Upsert
    suspend fun guardar(pedido: PedidoEntity)

    @Query("DELETE FROM pedidos WHERE id = :id")
    suspend fun eliminar(id: Long)

    @Query("DELETE FROM pedidos")
    suspend fun borrarTodos()

    @Upsert
    suspend fun guardarTodos(pedidos: List<PedidoEntity>)

    @Transaction
    suspend fun reemplazar(pedidos: List<PedidoEntity>) {
        borrarTodos()
        guardarTodos(pedidos)
    }
}

@Dao
interface IndicadorDao {
    @Query("SELECT * FROM indicadores ORDER BY nombre")
    fun observarTodos(): Flow<List<IndicadorEntity>>

    @Upsert
    suspend fun guardarTodos(indicadores: List<IndicadorEntity>)
}
