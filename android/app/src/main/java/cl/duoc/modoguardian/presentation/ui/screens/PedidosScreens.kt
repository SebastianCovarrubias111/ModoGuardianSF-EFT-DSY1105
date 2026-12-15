package cl.duoc.modoguardian.presentation.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.modoguardian.domain.model.*
import cl.duoc.modoguardian.presentation.navigation.Rutas
import cl.duoc.modoguardian.presentation.ui.components.*
import cl.duoc.modoguardian.presentation.viewmodel.PedidoFormViewModel
import cl.duoc.modoguardian.presentation.viewmodel.PedidosViewModel
import cl.duoc.modoguardian.utils.Formatos

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidosScreen(usuario: Usuario, vm: PedidosViewModel, onNavegar: (String) -> Unit) {
    val rol = usuario.rol
    val soloMios = rol.puede(Permiso.VER_MIS_PEDIDOS)
    val estado by vm.estado.collectAsStateWithLifecycle()
    val filtro by vm.filtro.collectAsStateWithLifecycle()
    val refrescando by vm.refrescando.collectAsStateWithLifecycle()
    val mensaje by vm.mensaje.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var porEliminar by remember { mutableStateOf<Pedido?>(null) }

    LaunchedEffect(Unit) { vm.refrescar(soloMios) }
    EfectoSnackbar(mensaje, snackbar, vm::mensajeMostrado)

    PantallaPrincipal(
        if (soloMios) "Mis pedidos" else "Pedidos", rol, Rutas.PEDIDOS, onNavegar, snackbar,
        fab = {
            if (rol.puede(Permiso.GESTIONAR_PEDIDOS)) ExtendedFloatingActionButton(
                onClick = { onNavegar(Rutas.pedidoForm()) },
                icon = { Icon(Icons.Outlined.Add, null) }, text = { Text("Nuevo pedido") }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(filtro == null, { vm.onFiltro(null) }, { Text("Todos") }) }
                items(EstadoPedido.entries) { e ->
                    FilterChip(filtro == e, { vm.onFiltro(e) }, { Text(e.etiqueta) },
                        leadingIcon = if (filtro == e) ({ Icon(Icons.Outlined.Check, null, Modifier.size(16.dp)) }) else null)
                }
            }
            PullToRefreshBox(isRefreshing = refrescando, onRefresh = { vm.refrescar(soloMios) }, modifier = Modifier.fillMaxSize()) {
                when (val e = estado) {
                    UiState.Cargando -> VistaCargando("Cargando pedidos...")
                    UiState.Vacio -> VistaVacia("No hay pedidos",
                        if (filtro != null) "No hay pedidos en estado \"${filtro!!.etiqueta}\"." else "Cuando existan pedidos aparecerán aquí.",
                        Icons.Outlined.Inventory2)
                    is UiState.Error -> VistaError(e.mensaje) { vm.refrescar(soloMios) }
                    is UiState.Exito -> LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(e.datos, key = { it.id }) { p ->
                            TarjetaPedido(p, rol, Modifier.animateItem(),
                                onEditar = { onNavegar(Rutas.pedidoForm(p.id)) },
                                onEstado = { nuevo -> vm.cambiarEstado(p, nuevo) },
                                onEntrega = { onNavegar(Rutas.registrarEntrega(p.id)) },
                                onEliminar = { porEliminar = p })
                        }
                    }
                }
            }
        }
    }
    porEliminar?.let { p ->
        DialogoConfirmar("Eliminar pedido", "¿Eliminar el pedido #${p.id} (${p.descripcion})?",
            onConfirmar = { vm.eliminar(p); porEliminar = null }, onCancelar = { porEliminar = null })
    }
}

@Composable
private fun TarjetaPedido(
    p: Pedido, rol: Rol, modifier: Modifier,
    onEditar: () -> Unit, onEstado: (EstadoPedido) -> Unit, onEntrega: () -> Unit, onEliminar: () -> Unit
) {
    var expandido by remember { mutableStateOf(false) }
    var menuEstado by remember { mutableStateOf(false) }
    ElevatedCard(onClick = { expandido = !expandido }, modifier = modifier.fillMaxWidth().animateContentSize()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("#${p.id}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(p.descripcion, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f), maxLines = if (expandido) 3 else 1)
                ChipEstado(p.estado)
            }
            Spacer(Modifier.height(6.dp))
            Row {
                Text(p.clienteNombre, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text(Formatos.clp(p.monto), fontWeight = FontWeight.Bold)
            }
            if (expandido) {
                Spacer(Modifier.height(8.dp))
                Text("Dirección: ${p.clienteDireccion}", style = MaterialTheme.typography.bodySmall)
                Text("Creado: ${Formatos.fecha(p.fecha)} por ${p.creadoPor}", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (rol.puede(Permiso.REGISTRAR_ENTREGA) && !p.estado.esFinal) {
                        FilledTonalButton(onClick = onEntrega) { Icon(Icons.Outlined.LocalShipping, null); Spacer(Modifier.width(6.dp)); Text("Entregar") }
                    }
                    if (rol.puede(Permiso.CAMBIAR_ESTADO_PEDIDO) && p.estado.siguientes().isNotEmpty()) {
                        Box {
                            OutlinedButton(onClick = { menuEstado = true }) { Text("Estado") }
                            DropdownMenu(menuEstado, { menuEstado = false }) {
                                p.estado.siguientes().forEach { e ->
                                    DropdownMenuItem(text = { Text(e.etiqueta) }, onClick = { menuEstado = false; onEstado(e) },
                                        leadingIcon = { Icon(Icons.Outlined.SwapHoriz, null, tint = colorEstado(e)) })
                                }
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    if (rol.puede(Permiso.GESTIONAR_PEDIDOS) && !p.estado.esFinal) IconButton(onClick = onEditar) { Icon(Icons.Outlined.Edit, "Editar") }
                    if (rol.puede(Permiso.ELIMINAR_REGISTROS)) IconButton(onClick = onEliminar) {
                        Icon(Icons.Outlined.Delete, "Eliminar", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidoFormScreen(id: Long?, vm: PedidoFormViewModel, onVolver: () -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    var abierto by remember { mutableStateOf(false) }
    LaunchedEffect(id) { vm.cargar(id) }
    LaunchedEffect(ui.guardado) { if (ui.guardado) onVolver() }

    PantallaSecundaria(if (ui.id != null) "Editar pedido #${ui.id}" else "Nuevo pedido", onVolver) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BannerMensaje(ui.error)
            ExposedDropdownMenuBox(expanded = abierto, onExpandedChange = { abierto = it }) {
                OutlinedTextField(
                    value = ui.clienteSeleccionado?.nombre ?: "",
                    onValueChange = {}, readOnly = true,
                    label = { Text("Cliente") },
                    leadingIcon = { Icon(Icons.Outlined.Person, null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(abierto) },
                    isError = ui.errores["clienteId"] != null,
                    supportingText = {
                        ui.errores["clienteId"]?.let { Text(it) }
                            ?: if (ui.clientes.isEmpty()) Text("No hay clientes: crea uno primero") else null
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(abierto, { abierto = false }) {
                    ui.clientes.forEach { c ->
                        DropdownMenuItem(text = { Text("${c.nombre} (${c.rut})") }, onClick = { vm.onCliente(c.id); abierto = false })
                    }
                }
            }
            CampoTexto(ui.descripcion, vm::onDescripcion, "Descripción del pedido", Icons.Outlined.Description, ui.errores["descripcion"], lineas = 2)
            CampoTexto(ui.monto, vm::onMonto, "Monto (CLP)", Icons.Outlined.Payments, ui.errores["monto"],
                teclado = KeyboardType.Number, accionIme = ImeAction.Done,
                ayuda = ui.monto.toDoubleOrNull()?.let { Formatos.clp(it) })
            BotonPrincipal(if (ui.id != null) "Guardar cambios" else "Crear pedido", vm::guardar, ui.cargando, Icons.Outlined.Save)
        }
    }
}
