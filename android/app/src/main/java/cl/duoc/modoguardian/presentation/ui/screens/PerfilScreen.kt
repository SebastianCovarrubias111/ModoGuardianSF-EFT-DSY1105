package cl.duoc.modoguardian.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.modoguardian.domain.model.Usuario
import cl.duoc.modoguardian.presentation.navigation.Rutas
import cl.duoc.modoguardian.presentation.ui.components.*
import cl.duoc.modoguardian.presentation.viewmodel.PerfilViewModel
import cl.duoc.modoguardian.utils.Formatos

@Composable
fun PerfilScreen(usuario: Usuario, vm: PerfilViewModel, onNavegar: (String) -> Unit, onCerrarSesion: () -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var confirmarSalida by remember { mutableStateOf(false) }
    EfectoSnackbar(ui.mensaje, snackbar, vm::mensajeMostrado)

    PantallaPrincipal("Mi perfil", usuario.rol, Rutas.PERFIL, onNavegar, snackbar) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Avatar(Formatos.iniciales(ui.nombre), 84.dp)
                Spacer(Modifier.height(8.dp))
                Text(ui.email, style = MaterialTheme.typography.titleMedium)
                AssistChip(onClick = {}, label = { Text(ui.rol) }, leadingIcon = { Icon(Icons.Outlined.Shield, null) })
            }
            BannerMensaje(ui.error)
            Text("Datos personales", style = MaterialTheme.typography.titleMedium)
            CampoTexto(ui.nombre, vm::onNombre, "Nombre completo", Icons.Outlined.Person, ui.errores["nombre"])
            CampoTexto(ui.telefono, vm::onTelefono, "Teléfono", Icons.Outlined.Phone, ui.errores["telefono"], teclado = KeyboardType.Phone)
            Text("Cambiar contraseña (opcional)", style = MaterialTheme.typography.titleMedium)
            CampoPassword(ui.passwordActual, vm::onPasswordActual, "Contraseña actual", ui.errores["passwordActual"])
            CampoPassword(ui.passwordNueva, vm::onPasswordNueva, "Nueva contraseña", ui.errores["passwordNueva"],
                ayuda = "Déjala vacía si no quieres cambiarla")
            BotonPrincipal("Guardar cambios", vm::guardar, ui.cargando, Icons.Outlined.Save)
            OutlinedButton(onClick = { confirmarSalida = true }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Icon(Icons.AutoMirrored.Outlined.Logout, null); Spacer(Modifier.width(8.dp)); Text("Cerrar sesión")
            }
        }
    }
    if (confirmarSalida) {
        DialogoConfirmar("Cerrar sesión", "Se borrará la sesión guardada en este dispositivo.", "Cerrar sesión",
            onConfirmar = { confirmarSalida = false; onCerrarSesion() }, onCancelar = { confirmarSalida = false })
    }
}
