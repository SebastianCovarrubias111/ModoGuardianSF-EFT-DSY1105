package cl.duoc.modoguardian.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.modoguardian.domain.model.Usuario
import cl.duoc.modoguardian.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface EstadoSesion {
    data object Verificando : EstadoSesion
    data object SinSesion : EstadoSesion
    data class Activa(val usuario: Usuario) : EstadoSesion
}

/** Estado global de la sesión, compartido por toda la navegación. */
class SesionViewModel(private val repo: AuthRepository) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoSesion>(EstadoSesion.Verificando)
    val estado: StateFlow<EstadoSesion> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            repo.restaurarSesion()
            repo.sesion.collect { s ->
                _estado.value = if (s == null) EstadoSesion.SinSesion else EstadoSesion.Activa(s.usuario)
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch { repo.cerrarSesion() }
    }
}
