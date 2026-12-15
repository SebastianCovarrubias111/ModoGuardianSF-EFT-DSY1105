package cl.duoc.modoguardian.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.modoguardian.domain.model.Indicador
import cl.duoc.modoguardian.domain.model.UiState
import cl.duoc.modoguardian.domain.model.Usuario
import cl.duoc.modoguardian.presentation.navigation.Rutas
import cl.duoc.modoguardian.presentation.ui.components.*
import cl.duoc.modoguardian.presentation.viewmodel.IndicadoresViewModel
import cl.duoc.modoguardian.utils.Formatos

/** API externa: indicadores económicos de Chile desde https://mindicador.cl */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndicadoresScreen(usuario: Usuario, vm: IndicadoresViewModel, onNavegar: (String) -> Unit) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val refrescando by vm.refrescando.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.refrescar() }

    PantallaPrincipal("Indicadores económicos", usuario.rol, Rutas.INDICADORES, onNavegar, acciones = {
        IconButton(onClick = vm::refrescar) { Icon(Icons.Outlined.Refresh, "Actualizar") }
    }) { padding ->
        PullToRefreshBox(refrescando, vm::refrescar, Modifier.padding(padding).fillMaxSize()) {
            when (val e = estado) {
                UiState.Cargando -> VistaCargando("Consultando mindicador.cl...")
                UiState.Vacio -> VistaVacia("Sin indicadores", "La API externa no devolvió datos.", Icons.Outlined.QueryStats)
                is UiState.Error -> VistaError(e.mensaje, vm::refrescar)
                is UiState.Exito -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (error != null) item {
                        BannerMensaje("Sin conexión: mostrando los últimos datos guardados en el teléfono.")
                    }
                    item {
                        Text("Fuente: mindicador.cl (Banco Central de Chile). Útil para cotizar pedidos en UF o dólares.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    items(e.datos, key = { it.codigo }) { TarjetaIndicador(it, Modifier.animateItem()) }
                }
            }
        }
    }
}

private fun icono(codigo: String): ImageVector = when (codigo) {
    "dolar" -> Icons.Outlined.AttachMoney
    "euro" -> Icons.Outlined.Euro
    "bitcoin" -> Icons.Outlined.CurrencyBitcoin
    "ipc" -> Icons.Outlined.Percent
    else -> Icons.Outlined.AccountBalance
}

@Composable
private fun TarjetaIndicador(i: Indicador, modifier: Modifier) {
    ElevatedCard(modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center) { Icon(icono(i.codigo), null, tint = MaterialTheme.colorScheme.onSecondaryContainer) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(i.nombre, style = MaterialTheme.typography.titleMedium)
                Text("Actualizado: ${Formatos.fecha(i.fecha)}", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(Formatos.indicador(i.valor, i.unidad), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}
