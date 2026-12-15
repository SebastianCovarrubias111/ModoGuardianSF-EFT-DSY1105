package cl.duoc.modoguardian.repository

import cl.duoc.modoguardian.data.database.dao.IndicadorDao
import cl.duoc.modoguardian.data.network.aDominio
import cl.duoc.modoguardian.data.network.aEntities
import cl.duoc.modoguardian.data.network.api.MindicadorApi
import cl.duoc.modoguardian.domain.model.AppError
import cl.duoc.modoguardian.domain.model.Indicador
import cl.duoc.modoguardian.domain.model.Resultado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repositorio propio de la API externa mindicador.cl.
 * Sus datos se guardan en su propia tabla de Room, separados de los del backend.
 */
class IndicadoresRepository(
    private val api: MindicadorApi,
    private val dao: IndicadorDao,
    private val reloj: () -> Long = System::currentTimeMillis
) : BaseRepository() {

    val indicadores: Flow<List<Indicador>> = dao.observarTodos().map { lista -> lista.map { it.aDominio() } }

    suspend fun refrescar(): Resultado<Int> = when (val r = llamar { api.indicadores().aEntities(reloj()) }) {
        is Resultado.Error -> r
        is Resultado.Exito ->
            if (r.datos.isEmpty()) Resultado.Error(AppError.Desconocido("La API externa no devolvió indicadores"))
            else {
                dao.guardarTodos(r.datos)
                Resultado.Exito(r.datos.size)
            }
    }
}
