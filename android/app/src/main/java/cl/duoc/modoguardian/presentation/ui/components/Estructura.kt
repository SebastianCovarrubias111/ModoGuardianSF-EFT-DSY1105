package cl.duoc.modoguardian.presentation.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import cl.duoc.modoguardian.domain.model.Rol
import cl.duoc.modoguardian.presentation.navigation.Pestana

/** Estructura común de las pantallas principales: barra superior + barra inferior por rol. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipal(
    titulo: String,
    rol: Rol,
    rutaActual: String,
    onNavegar: (String) -> Unit,
    snackbar: SnackbarHostState = SnackbarHostState(),
    acciones: @Composable RowScope.() -> Unit = {},
    fab: @Composable () -> Unit = {},
    contenido: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(titulo) }, actions = acciones) },
        bottomBar = {
            NavigationBar {
                Pestana.para(rol).forEach { p ->
                    NavigationBarItem(
                        selected = rutaActual == p.ruta,
                        onClick = { if (rutaActual != p.ruta) onNavegar(p.ruta) },
                        icon = { Icon(p.icono, contentDescription = p.etiqueta) },
                        label = { Text(p.etiqueta) }
                    )
                }
            }
        },
        floatingActionButton = fab,
        snackbarHost = { SnackbarHost(snackbar) },
        content = contenido
    )
}

/** Estructura de pantallas secundarias (formularios): barra superior con botón volver. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaSecundaria(
    titulo: String,
    onVolver: () -> Unit,
    snackbar: SnackbarHostState = SnackbarHostState(),
    acciones: @Composable RowScope.() -> Unit = {},
    contenido: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                navigationIcon = { IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver") } },
                actions = acciones
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        content = contenido
    )
}
