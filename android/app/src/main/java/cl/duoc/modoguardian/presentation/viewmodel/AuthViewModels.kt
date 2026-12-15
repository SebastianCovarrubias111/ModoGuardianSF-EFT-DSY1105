package cl.duoc.modoguardian.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.modoguardian.domain.model.AppError
import cl.duoc.modoguardian.domain.model.Resultado
import cl.duoc.modoguardian.domain.validation.Validadores
import cl.duoc.modoguardian.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Convierte errores de validación del servidor (campos) a mensajes por campo. */
internal fun AppError.camposServidor(): Map<String, String> = (this as? AppError.Validacion)?.campos.orEmpty()

// =============================== LOGIN ===================================
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val errorEmail: String? = null,
    val errorPassword: String? = null,
    val cargando: Boolean = false,
    val error: String? = null,
    val exito: Boolean = false
)

class LoginViewModel(private val repo: AuthRepository) : ViewModel() {
    private val _ui = MutableStateFlow(LoginUiState())
    val ui: StateFlow<LoginUiState> = _ui.asStateFlow()

    fun onEmail(v: String) = _ui.update { it.copy(email = v, errorEmail = null, error = null) }
    fun onPassword(v: String) = _ui.update { it.copy(password = v, errorPassword = null, error = null) }

    fun validar(): Boolean {
        val s = _ui.value
        val eE = Validadores.email(s.email)
        val eP = Validadores.passwordLogin(s.password)
        _ui.update { it.copy(errorEmail = eE, errorPassword = eP) }
        return eE == null && eP == null
    }

    fun ingresar() {
        if (!validar() || _ui.value.cargando) return
        _ui.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val r = repo.login(_ui.value.email, _ui.value.password)) {
                is Resultado.Exito -> _ui.update { it.copy(cargando = false, exito = true) }
                is Resultado.Error -> _ui.update { it.copy(cargando = false, error = r.error.mensaje) }
            }
        }
    }
}

// =============================== REGISTRO ================================
data class RegistroUiState(
    val nombre: String = "",
    val email: String = "",
    val telefono: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val aceptaTerminos: Boolean = false,
    val errores: Map<String, String> = emptyMap(),
    val cargando: Boolean = false,
    val error: String? = null,
    val exito: Boolean = false
)

class RegistroViewModel(private val repo: AuthRepository) : ViewModel() {
    private val _ui = MutableStateFlow(RegistroUiState())
    val ui: StateFlow<RegistroUiState> = _ui.asStateFlow()

    private fun limpiar(campo: String, f: (RegistroUiState) -> RegistroUiState) =
        _ui.update { f(it).copy(errores = it.errores - campo, error = null) }

    fun onNombre(v: String) = limpiar("nombre") { it.copy(nombre = v) }
    fun onEmail(v: String) = limpiar("email") { it.copy(email = v) }
    fun onTelefono(v: String) = limpiar("telefono") { it.copy(telefono = v.filter { c -> c.isDigit() || c == '+' }) }
    fun onPassword(v: String) = limpiar("password") { it.copy(password = v) }
    fun onConfirmacion(v: String) = limpiar("confirmacion") { it.copy(confirmacion = v) }
    fun onTerminos(v: Boolean) = limpiar("terminos") { it.copy(aceptaTerminos = v) }

    fun validar(): Boolean {
        val s = _ui.value
        val errores = buildMap {
            Validadores.nombre(s.nombre)?.let { put("nombre", it) }
            Validadores.email(s.email)?.let { put("email", it) }
            Validadores.telefono(s.telefono)?.let { put("telefono", it) }
            Validadores.password(s.password)?.let { put("password", it) }
            Validadores.confirmacion(s.password, s.confirmacion)?.let { put("confirmacion", it) }
            if (!s.aceptaTerminos) put("terminos", "Debes aceptar los términos")
        }
        _ui.update { it.copy(errores = errores) }
        return errores.isEmpty()
    }

    fun registrar() {
        if (!validar() || _ui.value.cargando) return
        val s = _ui.value
        _ui.update { it.copy(cargando = true) }
        viewModelScope.launch {
            when (val r = repo.registrar(s.nombre, s.email, s.password, s.telefono)) {
                is Resultado.Exito -> _ui.update { it.copy(cargando = false, exito = true) }
                is Resultado.Error -> _ui.update {
                    it.copy(cargando = false, error = r.error.mensaje, errores = it.errores + r.error.camposServidor())
                }
            }
        }
    }
}

// ======================= RECUPERAR CONTRASEÑA ============================
enum class PasoRecuperacion { SOLICITAR, RESTABLECER, LISTO }

data class RecuperarUiState(
    val paso: PasoRecuperacion = PasoRecuperacion.SOLICITAR,
    val email: String = "",
    val codigo: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val codigoInformado: String? = null,
    val errores: Map<String, String> = emptyMap(),
    val cargando: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null
)

class RecuperarViewModel(private val repo: AuthRepository) : ViewModel() {
    private val _ui = MutableStateFlow(RecuperarUiState())
    val ui: StateFlow<RecuperarUiState> = _ui.asStateFlow()

    fun onEmail(v: String) = _ui.update { it.copy(email = v, errores = it.errores - "email", error = null) }
    fun onCodigo(v: String) = _ui.update { it.copy(codigo = v.filter(Char::isDigit).take(6), errores = it.errores - "codigo", error = null) }
    fun onPassword(v: String) = _ui.update { it.copy(password = v, errores = it.errores - "password", error = null) }
    fun onConfirmacion(v: String) = _ui.update { it.copy(confirmacion = v, errores = it.errores - "confirmacion", error = null) }

    fun solicitarCodigo() {
        val err = Validadores.email(_ui.value.email)
        if (err != null) { _ui.update { it.copy(errores = mapOf("email" to err)) }; return }
        _ui.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val r = repo.solicitarRecuperacion(_ui.value.email)) {
                is Resultado.Exito -> _ui.update {
                    it.copy(cargando = false, paso = PasoRecuperacion.RESTABLECER, mensaje = r.datos.mensaje,
                        codigoInformado = r.datos.codigo)
                }
                is Resultado.Error -> _ui.update { it.copy(cargando = false, error = r.error.mensaje) }
            }
        }
    }

    fun restablecer() {
        val s = _ui.value
        val errores = buildMap {
            Validadores.codigo(s.codigo)?.let { put("codigo", it) }
            Validadores.password(s.password)?.let { put("password", it) }
            Validadores.confirmacion(s.password, s.confirmacion)?.let { put("confirmacion", it) }
        }
        if (errores.isNotEmpty()) { _ui.update { it.copy(errores = errores) }; return }
        _ui.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val r = repo.restablecer(s.email, s.codigo, s.password)) {
                is Resultado.Exito -> _ui.update { it.copy(cargando = false, paso = PasoRecuperacion.LISTO, mensaje = r.datos) }
                is Resultado.Error -> _ui.update { it.copy(cargando = false, error = r.error.mensaje) }
            }
        }
    }

    fun volver() = _ui.update { it.copy(paso = PasoRecuperacion.SOLICITAR, codigo = "", error = null) }
}

// ================================ PERFIL =================================
data class PerfilUiState(
    val nombre: String = "",
    val email: String = "",
    val rol: String = "",
    val telefono: String = "",
    val passwordActual: String = "",
    val passwordNueva: String = "",
    val errores: Map<String, String> = emptyMap(),
    val cargando: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null
)

class PerfilViewModel(private val repo: AuthRepository) : ViewModel() {
    private val _ui = MutableStateFlow(PerfilUiState())
    val ui: StateFlow<PerfilUiState> = _ui.asStateFlow()

    init {
        viewModelScope.launch {
            repo.sesion.collect { s ->
                if (s != null) _ui.update {
                    it.copy(nombre = s.usuario.nombre, email = s.usuario.email, rol = s.usuario.rol.etiqueta,
                        telefono = s.usuario.telefono.orEmpty())
                }
            }
        }
    }

    fun onNombre(v: String) = _ui.update { it.copy(nombre = v, errores = it.errores - "nombre") }
    fun onTelefono(v: String) = _ui.update { it.copy(telefono = v.filter { c -> c.isDigit() || c == '+' }, errores = it.errores - "telefono") }
    fun onPasswordActual(v: String) = _ui.update { it.copy(passwordActual = v, errores = it.errores - "passwordActual") }
    fun onPasswordNueva(v: String) = _ui.update { it.copy(passwordNueva = v, errores = it.errores - "passwordNueva") }
    fun mensajeMostrado() = _ui.update { it.copy(mensaje = null, error = null) }

    fun guardar() {
        val s = _ui.value
        val errores = buildMap {
            Validadores.nombre(s.nombre)?.let { put("nombre", it) }
            Validadores.telefono(s.telefono)?.let { put("telefono", it) }
            if (s.passwordNueva.isNotEmpty()) {
                Validadores.password(s.passwordNueva)?.let { put("passwordNueva", it) }
                if (s.passwordActual.isEmpty()) put("passwordActual", "Ingresa tu contraseña actual")
            }
        }
        if (errores.isNotEmpty()) { _ui.update { it.copy(errores = errores) }; return }
        _ui.update { it.copy(cargando = true) }
        viewModelScope.launch {
            when (val r = repo.actualizarPerfil(s.nombre, s.telefono, s.passwordActual, s.passwordNueva)) {
                is Resultado.Exito -> _ui.update {
                    it.copy(cargando = false, passwordActual = "", passwordNueva = "", mensaje = "Perfil actualizado correctamente")
                }
                is Resultado.Error -> _ui.update { it.copy(cargando = false, error = r.error.mensaje) }
            }
        }
    }
}
