package cl.duoc.modoguardian.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.modoguardian.domain.model.Cliente
import cl.duoc.modoguardian.domain.model.Permiso
import cl.duoc.modoguardian.domain.model.UiState
import cl.duoc.modoguardian.domain.model.Usuario
import cl.duoc.modoguardian.presentation.navigation.Rutas
import cl.duoc.modoguardian.presentation.ui.components.*
import cl.duoc.modoguardian.presentation.viewmodel.ClienteFormViewModel
import cl.duoc.modoguardian.presentation.viewmodel.ClientesViewModel
import cl.duoc.modoguardian.utils.Formatos

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientesScreen(usuario: Usuario, vm: ClientesViewModel, onNavegar: (String) -> Unit) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val busqueda by vm.busqueda.collectAsStateWithLifecycle()
    val refrescando by vm.refrescando.collectAsStateWithLifecycle()
    val mensaje by vm.mensaje.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var porEliminar by remember { mutableStateOf<Cliente?>(null) }
    val puedeGestionar = usuario.rol.puede(Permiso.GESTIONAR_CLIENTES)
    val puedeEliminar = usuario.rol.puede(Permiso.ELIMINAR_REGISTROS)

    LaunchedEffect(Unit) { vm.refrescar() }
    EfectoSnackbar(mensaje, snackbar, vm::mensajeMostrado)

    PantallaPrincipal(
        "Clientes", usuario.rol, Rutas.CLIENTES, onNavegar, snackbar,
        fab = {
            if (puedeGestionar) ExtendedFloatingActionButton(
                onClick = { onNavegar(Rutas.clienteForm()) },
                icon = { Icon(Icons.Outlined.PersonAdd, null) }, text = { Text("Nuevo cliente") }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = busqueda, onValueChange = vm::onBusqueda,
                placeholder = { Text("Buscar por nombre o RUT") },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                trailingIcon = { if (busqueda.isNotEmpty()) IconButton(onClick = { vm.onBusqueda("") }) { Icon(Icons.Outlined.Close, "Limpiar") } },
                singleLine = true, shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )
            PullToRefreshBox(isRefreshing = refrescando, onRefresh = vm::refrescar, modifier = Modifier.fillMaxSize()) {
                when (val e = estado) {
                    UiState.Cargando -> VistaCargando("Cargando clientes...")
                    UiState.Vacio -> VistaVacia(
                        if (busqueda.isBlank()) "Aún no hay clientes" else "Sin resultados",
                        if (busqueda.isBlank()) "Los clientes registrados aparecerán aquí." else "No hay clientes que coincidan con \"$busqueda\".",
                        Icons.Outlined.Groups
                    )
                    is UiState.Error -> VistaError(e.mensaje, vm::refrescar)
                    is UiState.Exito -> LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(e.datos, key = { it.id }) { c ->
                            TarjetaCliente(
                                c, Modifier.animateItem(),
                                onEditar = if (puedeGestionar) ({ onNavegar(Rutas.clienteForm(c.id)) }) else null,
                                onEliminar = if (puedeEliminar) ({ porEliminar = c }) else null
                            )
                        }
                    }
                }
            }
        }
    }

    porEliminar?.let { c ->
        DialogoConfirmar("Eliminar cliente", "¿Eliminar a ${c.nombre}? Esta acción no se puede deshacer.",
            onConfirmar = { vm.eliminar(c); porEliminar = null }, onCancelar = { porEliminar = null })
    }
}

@Composable
private fun TarjetaCliente(c: Cliente, modifier: Modifier, onEditar: (() -> Unit)?, onEliminar: (() -> Unit)?) {
    ElevatedCard(modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(Formatos.iniciales(c.nombre))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(c.nombre, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("RUT ${c.rut} · ${c.email}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Place, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(c.direccion, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            onEditar?.let { IconButton(onClick = it) { Icon(Icons.Outlined.Edit, "Editar") } }
            onEliminar?.let { IconButton(onClick = it) { Icon(Icons.Outlined.Delete, "Eliminar", tint = MaterialTheme.colorScheme.error) } }
        }
    }
}

@Composable
fun ClienteFormScreen(id: Long?, vm: ClienteFormViewModel, onVolver: () -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    LaunchedEffect(id) { vm.cargar(id) }
    LaunchedEffect(ui.guardado) { if (ui.guardado) onVolver() }

    PantallaSecundaria(if (ui.esEdicion) "Editar cliente" else "Nuevo cliente", onVolver) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BannerMensaje(ui.error)
            CampoTexto(ui.nombre, vm::onNombre, "Nombre o razón social", Icons.Outlined.Badge, ui.errores["nombre"])
            CampoTexto(ui.rut, vm::onRut, "RUT", Icons.Outlined.Fingerprint, ui.errores["rut"], ayuda = "Sin puntos y con guion: 12345678-5")
            CampoTexto(ui.email, vm::onEmail, "Correo", Icons.Outlined.Email, ui.errores["email"], teclado = KeyboardType.Email,
                ayuda = "Si coincide con una cuenta Cliente, verá sus pedidos en la app")
            CampoTexto(ui.telefono, vm::onTelefono, "Teléfono (opcional)", Icons.Outlined.Phone, ui.errores["telefono"], teclado = KeyboardType.Phone)
            CampoTexto(ui.direccion, vm::onDireccion, "Dirección de despacho", Icons.Outlined.Place, ui.errores["direccion"], accionIme = ImeAction.Done)
            BotonPrincipal(if (ui.esEdicion) "Guardar cambios" else "Crear cliente", vm::guardar, ui.cargando, Icons.Outlined.Save)
        }
    }
}
