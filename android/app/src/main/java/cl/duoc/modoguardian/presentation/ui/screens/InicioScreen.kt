package cl.duoc.modoguardian.presentation.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.modoguardian.domain.model.Permiso
import cl.duoc.modoguardian.domain.model.Resumen
import cl.duoc.modoguardian.domain.model.UiState
import cl.duoc.modoguardian.domain.model.Usuario
import cl.duoc.modoguardian.presentation.navigation.Rutas
import cl.duoc.modoguardian.presentation.ui.components.*
import cl.duoc.modoguardian.presentation.ui.theme.*
import cl.duoc.modoguardian.presentation.viewmodel.HomeViewModel
import cl.duoc.modoguardian.utils.Formatos

@Composable
fun InicioScreen(usuario: Usuario, vm: HomeViewModel, onNavegar: (String) -> Unit) {
    val rol = usuario.rol
    val resumen by vm.resumen.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { if (rol.puede(Permiso.VER_RESUMEN)) vm.cargar() }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    PantallaPrincipal("Inicio", rol, Rutas.INICIO, onNavegar) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tarjeta de bienvenida
            Row(
                Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
                    .background(Brush.linearGradient(listOf(Indigo20, Indigo40, Violet60))).padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Avatar(Formatos.iniciales(usuario.nombre), 52.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Hola, ${usuario.nombre.substringBefore(' ')}", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text("Rol: ${rol.etiqueta}", color = Indigo90)
                }
                LogoGuardian(tamano = 44.dp)
            }

            AnimatedVisibility(visible, enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 3 }) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (rol.puede(Permiso.VER_RESUMEN)) {
                        Text("Resumen de operaciones", style = MaterialTheme.typography.titleMedium)
                        when (val r = resumen) {
                            UiState.Cargando -> LinearProgressIndicator(Modifier.fillMaxWidth())
                            is UiState.Error -> BannerMensaje(r.mensaje)
                            is UiState.Exito -> GrillaResumen(r.datos)
                            UiState.Vacio -> Unit
                        }
                    }
                    Text("Accesos rápidos", style = MaterialTheme.typography.titleMedium)
                    if (rol.puede(Permiso.VER_MIS_PEDIDOS)) {
                        Acceso(Icons.Outlined.Inventory2, "Mis pedidos", "Revisa el estado de tus envíos") { onNavegar(Rutas.PEDIDOS) }
                    }
                    if (rol.puede(Permiso.GESTIONAR_PEDIDOS)) {
                        Acceso(Icons.Outlined.AddBox, "Nuevo pedido", "Crea un pedido para un cliente") { onNavegar(Rutas.pedidoForm()) }
                    }
                    if (rol.puede(Permiso.REGISTRAR_ENTREGA)) {
                        Acceso(Icons.Outlined.LocalShipping, "Registrar entrega", "Elige un pedido en ruta y adjunta foto + GPS") { onNavegar(Rutas.PEDIDOS) }
                    }
                    if (rol.puede(Permiso.VER_ENTREGAS)) {
                        Acceso(Icons.Outlined.PhotoCamera, "Entregas registradas", "Evidencias con foto y ubicación") { onNavegar(Rutas.ENTREGAS) }
                    }
                    if (rol.puede(Permiso.VER_USUARIOS)) {
                        Acceso(Icons.Outlined.ManageAccounts, "Usuarios y roles",
                            if (rol.puede(Permiso.GESTIONAR_USUARIOS)) "Crea usuarios y asigna roles" else "Consulta el equipo") { onNavegar(Rutas.USUARIOS) }
                    }
                    Acceso(Icons.Outlined.QueryStats, "Indicadores económicos", "UF, dólar, euro y más (mindicador.cl)") { onNavegar(Rutas.INDICADORES) }
                }
            }
        }
    }
}

@Composable
private fun GrillaResumen(r: Resumen) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Metrica("Clientes", r.clientes, Icons.Outlined.Groups, Indigo60, Modifier.weight(1f))
            Metrica("Pedidos", r.pedidos, Icons.Outlined.Inventory2, Violet60, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Metrica("Pendientes", r.pendientes, Icons.Outlined.Schedule, EstadoPendiente, Modifier.weight(1f))
            Metrica("En ruta", r.enRuta, Icons.Outlined.LocalShipping, EstadoEnRuta, Modifier.weight(1f))
            Metrica("Entregados", r.entregados, Icons.Outlined.TaskAlt, EstadoEntregado, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Metrica(titulo: String, valor: Long, icono: ImageVector, color: Color, modifier: Modifier) {
    ElevatedCard(modifier) {
        Column(Modifier.padding(14.dp)) {
            Icon(icono, null, tint = color)
            Spacer(Modifier.height(6.dp))
            Text(valor.toString(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(titulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Acceso(icono: ImageVector, titulo: String, detalle: String, onClick: () -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                Icon(icono, null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium)
                Text(detalle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Outlined.ChevronRight, null)
        }
    }
}
