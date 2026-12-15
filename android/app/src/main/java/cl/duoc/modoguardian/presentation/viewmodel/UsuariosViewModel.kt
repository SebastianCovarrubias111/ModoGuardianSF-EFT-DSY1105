package cl.duoc.modoguardian.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.modoguardian.domain.model.Resultado
import cl.duoc.modoguardian.domain.model.Rol
import cl.duoc.modoguardian.domain.model.UiState
import cl.duoc.modoguardian.domain.model.Usuario
import cl.duoc.modoguardian.domain.validation.Validadores
import cl.duoc.modoguardian.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NuevoUsuarioForm(
    val nombre: String = "",
    val email: String = "",
    val password: String = "",
    val rol: Rol = Rol.OPERADOR,
    val errores: Map<String, String> = emptyMap()
)

/** Gestión de usuarios: ADMIN crea, cambia roles y elimina; SUPERVISOR solo consulta. */
class UsuariosViewModel(private val repo: UsuarioRepository) : ViewModel() {

    private val _estado = MutableStateFlow<UiState<List<Usuario>>>(UiState.Cargando)
    val estado: StateFlow<UiState<List<Usuario>>> = _estado.asStateFlow()
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()
    private val _form = MutableStateFlow<NuevoUsuarioForm?>(null)
    val form: StateFlow<NuevoUsuarioForm?> = _form.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _estado.value = when (val r = repo.listar()) {
                is Resultado.Exito -> if (r.datos.isEmpty()) UiState.Vacio else UiState.Exito(r.datos)
                is Resultado.Error -> UiState.Error(r.error.mensaje)
            }
        }
    }

    fun cambiarRol(u: Usuario, rol: Rol, activo: Boolean = u.activo) {
        viewModelScope.launch {
            when (val r = repo.cambiarRol(u.id, rol, activo)) {
                is Resultado.Exito -> { _mensaje.value = "${u.nombre}: ${rol.etiqueta}${if (!activo) " (desactivado)" else ""}"; cargar() }
                is Resultado.Error -> _mensaje.value = r.error.mensaje
            }
        }
    }

    fun eliminar(u: Usuario) {
        viewModelScope.launch {
            when (val r = repo.eliminar(u.id)) {
                is Resultado.Exito -> { _mensaje.value = "Usuario ${u.email} eliminado"; cargar() }
                is Resultado.Error -> _mensaje.value = r.error.mensaje
            }
        }
    }

    fun abrirFormulario() { _form.value = NuevoUsuarioForm() }
    fun cerrarFormulario() { _form.value = null }
    fun editarFormulario(f: (NuevoUsuarioForm) -> NuevoUsuarioForm) = _form.update { it?.let(f) }

    fun crear() {
        val f = _form.value ?: return
        val errores = buildMap {
            Validadores.nombre(f.nombre)?.let { put("nombre", it) }
            Validadores.email(f.email)?.let { put("email", it) }
            Validadores.password(f.password)?.let { put("password", it) }
        }
        if (errores.isNotEmpty()) { _form.value = f.copy(errores = errores); return }
        viewModelScope.launch {
            when (val r = repo.crear(f.nombre, f.email, f.password, "", f.rol)) {
                is Resultado.Exito -> { _form.value = null; _mensaje.value = "Usuario ${r.datos.email} creado"; cargar() }
                is Resultado.Error -> _mensaje.value = r.error.mensaje
            }
        }
    }

    fun mensajeMostrado() { _mensaje.value = null }
}
