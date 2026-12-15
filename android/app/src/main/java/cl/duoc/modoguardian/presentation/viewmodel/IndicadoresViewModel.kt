package cl.duoc.modoguardian.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.modoguardian.domain.model.Indicador
import cl.duoc.modoguardian.domain.model.Resultado
import cl.duoc.modoguardian.domain.model.UiState
import cl.duoc.modoguardian.repository.IndicadoresRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/** Consume la API externa mindicador.cl: carga, error de conexión, sin datos y caché offline. */
class IndicadoresViewModel(private val repo: IndicadoresRepository) : ViewModel() {

    private val _carga = MutableStateFlow(CargaRemota())
    val refrescando: StateFlow<Boolean> = _carga.map { it.refrescando }.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    /** Error de la última actualización (se muestra aunque haya datos en caché). */
    val error: StateFlow<String?> = _carga.map { it.error }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val estado: StateFlow<UiState<List<Indicador>>> = combine(repo.indicadores, _carga) { lista, carga ->
        estadoLista(lista, lista, carga)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Cargando)

    fun refrescar() {
        viewModelScope.launch {
            _carga.update { it.copy(refrescando = true) }
            val error = (repo.refrescar() as? Resultado.Error)?.error?.mensaje
            _carga.value = CargaRemota(refrescando = false, inicial = false, error = error)
        }
    }
}
