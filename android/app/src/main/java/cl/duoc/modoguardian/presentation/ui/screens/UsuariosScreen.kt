package cl.duoc.modoguardian.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.modoguardian.domain.model.Permiso
import cl.duoc.modoguardian.domain.model.Rol
import cl.duoc.modoguardian.domain.model.UiState
import cl.duoc.modoguardian.domain.model.Usuario
import cl.duoc.modoguardian.presentation.ui.components.*
import cl.duoc.modoguardian.presentation.viewmodel.UsuariosViewModel
import cl.duoc.modoguardian.utils.Formatos

@Composable
fun UsuariosScreen(usuario: Usuario, vm: UsuariosViewModel, onVolver: () -> Unit) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val mensaje by vm.mensaje.collectAsStateWithLifecycle()
    val form by vm.form.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val esAdmin = usuario.rol.puede(Permiso.GESTIONAR_USUARIOS)
    var porEliminar by remember { mutableStateOf<Usuario?>(null) }
    LaunchedEffect(Unit) { vm.cargar() }
    EfectoSnackbar(mensaje, snackbar, vm::mensajeMostrado)

    PantallaSecundaria("Usuarios y roles", onVolver, snackbar, acciones = {
        if (esAdmin) IconButton(onClick = vm::abrirFormulario) { Icon(Icons.Outlined.PersonAdd, "Nuevo usuario") }
    }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (val e = estado) {
                UiState.Cargando -> VistaCargando()
                UiState.Vacio -> VistaVacia("Sin usuarios", "No hay usuarios registrados.")
                is UiState.Error -> VistaError(e.mensaje, vm::cargar)
                is UiState.Exito -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!esAdmin) item { BannerMensaje("Como Supervisor solo puedes consultar. Los cambios de rol los hace un Administrador.", esError = false) }
                    items(e.datos, key = { it.id }) { u ->
                        FilaUsuario(u, esAdmin && u.email != usuario.email, Modifier.animateItem(),
                            onRol = { rol -> vm.cambiarRol(u, rol) },
                            onActivo = { vm.cambiarRol(u, u.rol, !u.activo) },
                            onEliminar = { porEliminar = u })
                    }
                }
            }
        }
    }

    form?.let { f ->
        AlertDialog(
            onDismissRequest = vm::cerrarFormulario,
            title = { Text("Nuevo usuario") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CampoTexto(f.nombre, { v -> vm.editarFormulario { it.copy(nombre = v, errores = it.errores - "nombre") } },
                        "Nombre", Icons.Outlined.Person, f.errores["nombre"])
                    CampoTexto(f.email, { v -> vm.editarFormulario { it.copy(email = v, errores = it.errores - "email") } },
                        "Correo", Icons.Outlined.Email, f.errores["email"], teclado = KeyboardType.Email)
                    CampoPassword(f.password, { v -> vm.editarFormulario { it.copy(password = v, errores = it.errores - "password") } },
                        "Contraseña temporal", f.errores["password"])
                    Text("Rol", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Rol.entries.forEach { r ->
                            FilterChip(f.rol == r, { vm.editarFormulario { it.copy(rol = r) } }, { Text(r.etiqueta, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = vm::crear) { Text("Crear") } },
            dismissButton = { TextButton(onClick = vm::cerrarFormulario) { Text("Cancelar") } }
        )
    }
    porEliminar?.let { u ->
        DialogoConfirmar("Eliminar usuario", "¿Eliminar la cuenta ${u.email}?",
            onConfirmar = { vm.eliminar(u); porEliminar = null }, onCancelar = { porEliminar = null })
    }
}

@Composable
private fun FilaUsuario(u: Usuario, editable: Boolean, modifier: Modifier, onRol: (Rol) -> Unit, onActivo: () -> Unit, onEliminar: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    ElevatedCard(modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(Formatos.iniciales(u.nombre))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(u.nombre, style = MaterialTheme.typography.titleMedium)
                Text(u.email, style = MaterialTheme.typography.bodySmall)
                Text(if (u.activo) u.rol.etiqueta else "${u.rol.etiqueta} · desactivado",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (u.activo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
            }
            if (editable) Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Outlined.MoreVert, "Opciones") }
                DropdownMenu(menu, { menu = false }) {
                    Rol.entries.filter { it != u.rol }.forEach { r ->
                        DropdownMenuItem(text = { Text("Cambiar a ${r.etiqueta}") }, onClick = { menu = false; onRol(r) },
                            leadingIcon = { Icon(Icons.Outlined.Shield, null) })
                    }
                    DropdownMenuItem(text = { Text(if (u.activo) "Desactivar" else "Activar") }, onClick = { menu = false; onActivo() },
                        leadingIcon = { Icon(if (u.activo) Icons.Outlined.Block else Icons.Outlined.CheckCircle, null) })
                    DropdownMenuItem(text = { Text("Eliminar", color = MaterialTheme.colorScheme.error) }, onClick = { menu = false; onEliminar() },
                        leadingIcon = { Icon(Icons.Outlined.Delete, null, tint = MaterialTheme.colorScheme.error) })
                }
            }
        }
    }
}
