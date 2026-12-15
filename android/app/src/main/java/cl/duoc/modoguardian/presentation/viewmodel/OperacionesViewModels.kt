package cl.duoc.modoguardian.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.modoguardian.domain.model.*
import cl.duoc.modoguardian.domain.validation.Validadores
import cl.duoc.modoguardian.repository.ClienteRepository
import cl.duoc.modoguardian.repository.EntregaRepository
import cl.duoc.modoguardian.repository.PedidoRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * Estado de la carga remota de una lista. Al estar en UN solo StateFlow cada cambio
 * (inicio, fin, error) es un valor distinto y la pantalla siempre se recalcula.
 */
data class CargaRemota(val refrescando: Boolean = false, val inicial: Boolean = true, val error: String? = null)

/** Decide qué mostrar combinando los datos locales (Room) con el estado de la carga remota. */
internal fun <T> estadoLista(filtrada: List<T>, total: List<T>, carga: CargaRemota): UiState<List<T>> = when {
    filtrada.isNotEmpty() -> UiState.Exito(filtrada)
    carga.refrescando || carga.inicial -> UiState.Cargando
    carga.error != null && total.isEmpty() -> UiState.Error(carga.error)
    else -> UiState.Vacio
}

// ================================ INICIO =================================
class HomeViewModel(private val repo: EntregaRepository) : ViewModel() {
    private val _resumen = MutableStateFlow<UiState<Resumen>>(UiState.Cargando)
    val resumen: StateFlow<UiState<Resumen>> = _resumen.asStateFlow()

    fun cargar() {
        _resumen.value = UiState.Cargando
        viewModelScope.launch {
            _resumen.value = when (val r = repo.resumen()) {
                is Resultado.Exito -> UiState.Exito(r.datos)
                is Resultado.Error -> UiState.Error(r.error.mensaje)
            }
        }
    }
}

// =============================== CLIENTES ================================
class ClientesViewModel(private val repo: ClienteRepository) : ViewModel() {

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()
    private val _carga = MutableStateFlow(CargaRemota())
    val refrescando: StateFlow<Boolean> = _carga.map { it.refrescando }.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    /** Lista filtrada desde Room combinada con el texto de búsqueda. */
    val estado: StateFlow<UiState<List<Cliente>>> = combine(repo.clientes, _busqueda, _carga) { lista, q, carga ->
        val filtrada = if (q.isBlank()) lista else lista.filter {
            it.nombre.contains(q, ignoreCase = true) || it.rut.contains(q, ignoreCase = true)
        }
        estadoLista(filtrada, lista, carga)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Cargando)

    fun onBusqueda(v: String) { _busqueda.value = v }
    fun mensajeMostrado() { _mensaje.value = null }

    fun refrescar() {
        viewModelScope.launch {
            _carga.update { it.copy(refrescando = true) }
            val r = repo.refrescar()
            val error = (r as? Resultado.Error)?.error?.mensaje
            if (error != null) _mensaje.value = error
            _carga.value = CargaRemota(refrescando = false, inicial = false, error = error)
        }
    }

    fun eliminar(cliente: Cliente) {
        viewModelScope.launch {
            _mensaje.value = when (val r = repo.eliminar(cliente.id)) {
                is Resultado.Exito -> "Cliente \"${cliente.nombre}\" eliminado"
                is Resultado.Error -> r.error.mensaje
            }
        }
    }
}

data class ClienteFormUiState(
    val id: Long? = null,
    val nombre: String = "",
    val rut: String = "",
    val email: String = "",
    val telefono: String = "",
    val direccion: String = "",
    val errores: Map<String, String> = emptyMap(),
    val cargando: Boolean = false,
    val error: String? = null,
    val guardado: Boolean = false
) {
    val esEdicion: Boolean get() = id != null
}

class ClienteFormViewModel(private val repo: ClienteRepository) : ViewModel() {
    private val _ui = MutableStateFlow(ClienteFormUiState())
    val ui: StateFlow<ClienteFormUiState> = _ui.asStateFlow()

    fun cargar(id: Long?) {
        if (id == null || _ui.value.id == id) return
        viewModelScope.launch {
            repo.obtener(id)?.let { c ->
                _ui.value = ClienteFormUiState(c.id, c.nombre, c.rut, c.email, c.telefono.orEmpty(), c.direccion)
            }
        }
    }

    private fun set(campo: String, f: (ClienteFormUiState) -> ClienteFormUiState) =
        _ui.update { f(it).copy(errores = it.errores - campo, error = null) }

    fun onNombre(v: String) = set("nombre") { it.copy(nombre = v) }
    fun onRut(v: String) = set("rut") { it.copy(rut = v.filter { c -> c.isDigit() || c == '-' || c == 'k' || c == 'K' }) }
    fun onEmail(v: String) = set("email") { it.copy(email = v) }
    fun onTelefono(v: String) = set("telefono") { it.copy(telefono = v.filter { c -> c.isDigit() || c == '+' }) }
    fun onDireccion(v: String) = set("direccion") { it.copy(direccion = v) }

    fun validar(): Boolean {
        val s = _ui.value
        val e = buildMap {
            Validadores.nombre(s.nombre)?.let { put("nombre", it) }
            Validadores.rut(s.rut)?.let { put("rut", it) }
            Validadores.email(s.email)?.let { put("email", it) }
            Validadores.telefono(s.telefono)?.let { put("telefono", it) }
            Validadores.obligatorio(s.direccion, "La dirección")?.let { put("direccion", it) }
        }
        _ui.update { it.copy(errores = e) }
        return e.isEmpty()
    }

    fun guardar() {
        if (!validar() || _ui.value.cargando) return
        val s = _ui.value
        _ui.update { it.copy(cargando = true) }
        viewModelScope.launch {
            when (val r = repo.guardar(s.id, s.nombre, s.rut, s.email, s.telefono, s.direccion)) {
                is Resultado.Exito -> _ui.update { it.copy(cargando = false, guardado = true) }
                is Resultado.Error -> _ui.update { it.copy(cargando = false, error = r.error.mensaje, errores = it.errores + r.error.camposServidor()) }
            }
        }
    }
}

// ================================ PEDIDOS ================================
class PedidosViewModel(private val repo: PedidoRepository) : ViewModel() {

    private val _filtro = MutableStateFlow<EstadoPedido?>(null)
    val filtro: StateFlow<EstadoPedido?> = _filtro.asStateFlow()
    private val _carga = MutableStateFlow(CargaRemota())
    val refrescando: StateFlow<Boolean> = _carga.map { it.refrescando }.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    val estado: StateFlow<UiState<List<Pedido>>> = combine(repo.pedidos, _filtro, _carga) { lista, f, carga ->
        estadoLista(if (f == null) lista else lista.filter { it.estado == f }, lista, carga)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Cargando)

    fun onFiltro(estado: EstadoPedido?) { _filtro.value = estado }
    fun mensajeMostrado() { _mensaje.value = null }

    fun refrescar(soloMios: Boolean) {
        viewModelScope.launch {
            _carga.update { it.copy(refrescando = true) }
            val r = repo.refrescar(soloMios)
            val error = (r as? Resultado.Error)?.error?.mensaje
            if (error != null) _mensaje.value = error
            _carga.value = CargaRemota(refrescando = false, inicial = false, error = error)
        }
    }

    fun cambiarEstado(pedido: Pedido, nuevo: EstadoPedido) {
        viewModelScope.launch {
            _mensaje.value = when (val r = repo.cambiarEstado(pedido.id, nuevo)) {
                is Resultado.Exito -> "Pedido #${pedido.id}: ${nuevo.etiqueta}"
                is Resultado.Error -> r.error.mensaje
            }
        }
    }

    fun eliminar(pedido: Pedido) {
        viewModelScope.launch {
            _mensaje.value = when (val r = repo.eliminar(pedido.id)) {
                is Resultado.Exito -> "Pedido #${pedido.id} eliminado"
                is Resultado.Error -> r.error.mensaje
            }
        }
    }
}

data class PedidoFormUiState(
    val id: Long? = null,
    val clienteId: Long? = null,
    val descripcion: String = "",
    val monto: String = "",
    val clientes: List<Cliente> = emptyList(),
    val errores: Map<String, String> = emptyMap(),
    val cargando: Boolean = false,
    val error: String? = null,
    val guardado: Boolean = false
) {
    val clienteSeleccionado: Cliente? get() = clientes.firstOrNull { it.id == clienteId }
}

class PedidoFormViewModel(
    private val pedidos: PedidoRepository,
    private val clientes: ClienteRepository
) : ViewModel() {
    private val _ui = MutableStateFlow(PedidoFormUiState())
    val ui: StateFlow<PedidoFormUiState> = _ui.asStateFlow()

    init {
        viewModelScope.launch { clientes.clientes.collect { l -> _ui.update { it.copy(clientes = l) } } }
        viewModelScope.launch { clientes.refrescar() }
    }

    fun cargar(id: Long?) {
        if (id == null || _ui.value.id == id) return
        viewModelScope.launch {
            pedidos.obtener(id)?.let { p ->
                _ui.update {
                    it.copy(id = p.id, clienteId = p.clienteId, descripcion = p.descripcion,
                        monto = p.monto.toLong().toString())
                }
            }
        }
    }

    fun onCliente(id: Long) = _ui.update { it.copy(clienteId = id, errores = it.errores - "clienteId") }
    fun onDescripcion(v: String) = _ui.update { it.copy(descripcion = v, errores = it.errores - "descripcion") }
    fun onMonto(v: String) = _ui.update { it.copy(monto = v.filter(Char::isDigit), errores = it.errores - "monto") }

    fun validar(): Boolean {
        val s = _ui.value
        val e = buildMap {
            if (s.clienteId == null) put("clienteId", "Selecciona un cliente")
            Validadores.descripcion(s.descripcion)?.let { put("descripcion", it) }
            Validadores.monto(s.monto)?.let { put("monto", it) }
        }
        _ui.update { it.copy(errores = e) }
        return e.isEmpty()
    }

    fun guardar() {
        if (!validar() || _ui.value.cargando) return
        val s = _ui.value
        _ui.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val r = pedidos.guardar(s.id, s.clienteId!!, s.descripcion, Validadores.parsearMonto(s.monto))) {
                is Resultado.Exito -> _ui.update { it.copy(cargando = false, guardado = true) }
                is Resultado.Error -> _ui.update { it.copy(cargando = false, error = r.error.mensaje) }
            }
        }
    }
}

// =============================== ENTREGAS ================================
data class EntregaUiState(
    val pedido: Pedido? = null,
    val exitosa: Boolean = true,
    val fotoBase64: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val obteniendoUbicacion: Boolean = false,
    val observacion: String = "",
    val avisoPermiso: String? = null,
    val errores: Map<String, String> = emptyMap(),
    val cargando: Boolean = false,
    val error: String? = null,
    val guardado: Boolean = false
) {
    val tieneUbicacion: Boolean get() = latitud != null && longitud != null
}

/** Registro de entrega: integra cámara (foto) y GPS (coordenadas). La UI entrega los datos ya obtenidos. */
class RegistrarEntregaViewModel(
    private val entregas: EntregaRepository,
    private val pedidos: PedidoRepository
) : ViewModel() {
    private val _ui = MutableStateFlow(EntregaUiState())
    val ui: StateFlow<EntregaUiState> = _ui.asStateFlow()

    fun cargar(pedidoId: Long) {
        if (_ui.value.pedido?.id == pedidoId) return
        viewModelScope.launch { _ui.update { it.copy(pedido = pedidos.obtener(pedidoId)) } }
    }

    fun onExitosa(v: Boolean) = _ui.update { it.copy(exitosa = v, errores = it.errores - "foto") }
    fun onObservacion(v: String) = _ui.update { it.copy(observacion = v.take(255), errores = it.errores - "observacion") }
    fun onFoto(base64: String?) = _ui.update { it.copy(fotoBase64 = base64, errores = it.errores - "foto", avisoPermiso = null) }
    fun onBuscandoUbicacion() = _ui.update { it.copy(obteniendoUbicacion = true, avisoPermiso = null) }
    fun onUbicacion(lat: Double, lng: Double) =
        _ui.update { it.copy(latitud = lat, longitud = lng, obteniendoUbicacion = false, errores = it.errores - "ubicacion") }
    fun onUbicacionNoDisponible(motivo: String) = _ui.update { it.copy(obteniendoUbicacion = false, avisoPermiso = motivo) }
    fun onPermisoDenegado(recurso: String) = _ui.update {
        it.copy(obteniendoUbicacion = false,
            avisoPermiso = "Permiso de $recurso denegado. Puedes habilitarlo en Ajustes > Aplicaciones > Modo Guardián.")
    }

    fun validar(): Boolean {
        val s = _ui.value
        val e = buildMap {
            if (s.exitosa && s.fotoBase64 == null) put("foto", "Toma una foto como evidencia de la entrega")
            if (!s.tieneUbicacion) put("ubicacion", "Registra la ubicación GPS de la entrega")
            if (!s.exitosa && s.observacion.isBlank()) put("observacion", "Indica el motivo de la entrega fallida")
        }
        _ui.update { it.copy(errores = e) }
        return e.isEmpty()
    }

    fun guardar() {
        val s = _ui.value
        val pedido = s.pedido ?: return
        if (!validar() || s.cargando) return
        _ui.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val r = entregas.registrar(pedido.id, s.exitosa, s.latitud, s.longitud, s.fotoBase64, s.observacion)) {
                is Resultado.Exito -> _ui.update { it.copy(cargando = false, guardado = true) }
                is Resultado.Error -> _ui.update { it.copy(cargando = false, error = r.error.mensaje) }
            }
        }
    }
}

class EntregasViewModel(private val repo: EntregaRepository) : ViewModel() {
    private val _estado = MutableStateFlow<UiState<List<Entrega>>>(UiState.Cargando)
    val estado: StateFlow<UiState<List<Entrega>>> = _estado.asStateFlow()
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun cargar() {
        _estado.value = UiState.Cargando
        viewModelScope.launch {
            _estado.value = when (val r = repo.listar()) {
                is Resultado.Exito -> if (r.datos.isEmpty()) UiState.Vacio else UiState.Exito(r.datos)
                is Resultado.Error -> UiState.Error(r.error.mensaje)
            }
        }
    }

    fun eliminar(entrega: Entrega) {
        viewModelScope.launch {
            when (val r = repo.eliminar(entrega.id)) {
                is Resultado.Exito -> { _mensaje.value = "Entrega eliminada; el pedido volvió a pendiente"; cargar() }
                is Resultado.Error -> _mensaje.value = r.error.mensaje
            }
        }
    }

    fun mensajeMostrado() { _mensaje.value = null }
}
