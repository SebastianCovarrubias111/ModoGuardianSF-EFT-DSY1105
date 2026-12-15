package cl.duoc.modoguardian.presentation.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.modoguardian.domain.model.Entrega
import cl.duoc.modoguardian.domain.model.Permiso
import cl.duoc.modoguardian.domain.model.UiState
import cl.duoc.modoguardian.domain.model.Usuario
import cl.duoc.modoguardian.presentation.ui.components.*
import cl.duoc.modoguardian.presentation.ui.theme.EstadoCancelado
import cl.duoc.modoguardian.presentation.ui.theme.EstadoEntregado
import cl.duoc.modoguardian.presentation.viewmodel.EntregasViewModel
import cl.duoc.modoguardian.presentation.viewmodel.RegistrarEntregaViewModel
import cl.duoc.modoguardian.utils.CameraUtils
import cl.duoc.modoguardian.utils.Formatos
import cl.duoc.modoguardian.utils.ImageUtils
import cl.duoc.modoguardian.utils.LocationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Registro de entrega con DOS recursos nativos:
 *  1) Cámara (permiso CAMERA + ActivityResult TakePicture + FileProvider)
 *  2) GPS (permisos ACCESS_FINE/COARSE_LOCATION + FusedLocationProvider)
 * Si el usuario rechaza un permiso se muestra un aviso y un acceso a Ajustes; la app no se cae.
 */
@Composable
fun RegistrarEntregaScreen(pedidoId: Long, vm: RegistrarEntregaViewModel, locationHelper: LocationHelper, onVolver: () -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var uriFoto by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(pedidoId) { vm.cargar(pedidoId) }
    LaunchedEffect(ui.guardado) { if (ui.guardado) onVolver() }

    // ---- Cámara ----
    val tomarFoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = uriFoto
        if (ok && uri != null) scope.launch {
            val base64 = withContext(Dispatchers.IO) { ImageUtils.uriABase64(context, uri) }
            if (base64 != null) vm.onFoto(base64) else vm.onUbicacionNoDisponible("No se pudo procesar la foto")
        }
    }
    fun abrirCamara() {
        val uri = CameraUtils.crearUriFoto(context)
        uriFoto = uri
        tomarFoto.launch(uri)
    }
    val permisoCamara = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) abrirCamara() else vm.onPermisoDenegado("cámara")
    }

    // ---- GPS ----
    fun leerUbicacion() = scope.launch {
        vm.onBuscandoUbicacion()
        val loc = locationHelper.obtenerUbicacion()
        if (loc != null) vm.onUbicacion(loc.latitude, loc.longitude)
        else vm.onUbicacionNoDisponible("No se pudo obtener la ubicación. Activa el GPS del dispositivo e inténtalo otra vez.")
    }
    val permisoUbicacion = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { r ->
        if (r.values.any { it }) leerUbicacion() else vm.onPermisoDenegado("ubicación")
    }

    PantallaSecundaria("Registrar entrega", onVolver) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ui.pedido?.let { p ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Pedido #${p.id}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(p.descripcion, style = MaterialTheme.typography.titleMedium)
                        Text("${p.clienteNombre} · ${p.clienteDireccion}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            BannerMensaje(ui.error)
            BannerMensaje(ui.avisoPermiso)
            AnimatedVisibility(ui.avisoPermiso?.startsWith("Permiso") == true) {
                TextButton(onClick = {
                    context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)))
                }) { Icon(Icons.Outlined.Settings, null); Spacer(Modifier.width(6.dp)); Text("Abrir ajustes de la app") }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Entrega exitosa", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Switch(ui.exitosa, vm::onExitosa)
            }

            // Foto
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("1. Foto de evidencia", style = MaterialTheme.typography.titleMedium)
                    val bitmap = remember(ui.fotoBase64) { ImageUtils.base64ABitmap(ui.fotoBase64) }
                    Crossfade(bitmap, label = "foto") { bmp ->
                        if (bmp != null) Image(bmp.asImageBitmap(), "Foto de la entrega",
                            Modifier.fillMaxWidth().height(200.dp).clip(MaterialTheme.shapes.medium), contentScale = ContentScale.Crop)
                        else Box(Modifier.fillMaxWidth().height(120.dp).clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.PhotoCamera, null, Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    ui.errores["foto"]?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    FilledTonalButton(onClick = {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) abrirCamara()
                        else permisoCamara.launch(Manifest.permission.CAMERA)
                    }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.PhotoCamera, null); Spacer(Modifier.width(8.dp))
                        Text(if (ui.fotoBase64 == null) "Tomar foto" else "Repetir foto")
                    }
                }
            }

            // Ubicación
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("2. Ubicación GPS", style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (ui.tieneUbicacion) Icons.Outlined.MyLocation else Icons.Outlined.LocationOff, null,
                            tint = if (ui.tieneUbicacion) EstadoEntregado else MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(8.dp))
                        Text(Formatos.coordenadas(ui.latitud, ui.longitud))
                    }
                    ui.errores["ubicacion"]?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    FilledTonalButton(onClick = {
                        if (locationHelper.tienePermiso()) leerUbicacion()
                        else permisoUbicacion.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                    }, enabled = !ui.obteniendoUbicacion, modifier = Modifier.fillMaxWidth()) {
                        if (ui.obteniendoUbicacion) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        else Icon(Icons.Outlined.GpsFixed, null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (ui.obteniendoUbicacion) "Buscando señal GPS..." else "Obtener ubicación actual")
                    }
                }
            }

            CampoTexto(ui.observacion, vm::onObservacion, if (ui.exitosa) "Observación (opcional)" else "Motivo de la entrega fallida",
                Icons.Outlined.Notes, ui.errores["observacion"], lineas = 2)
            BotonPrincipal("Confirmar entrega", vm::guardar, ui.cargando, Icons.Outlined.TaskAlt)
        }
    }
}

@Composable
fun EntregasScreen(usuario: Usuario, vm: EntregasViewModel, onVolver: () -> Unit) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val mensaje by vm.mensaje.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    var porEliminar by remember { mutableStateOf<Entrega?>(null) }
    LaunchedEffect(Unit) { vm.cargar() }
    EfectoSnackbar(mensaje, snackbar, vm::mensajeMostrado)

    PantallaSecundaria("Entregas registradas", onVolver, snackbar, acciones = {
        IconButton(onClick = vm::cargar) { Icon(Icons.Outlined.Refresh, "Actualizar") }
    }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (val e = estado) {
                UiState.Cargando -> VistaCargando("Cargando entregas...")
                UiState.Vacio -> VistaVacia("Sin entregas", "Las entregas registradas por los operadores aparecerán aquí.", Icons.Outlined.LocalShipping)
                is UiState.Error -> VistaError(e.mensaje, vm::cargar)
                is UiState.Exito -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(e.datos, key = { it.id }) { en ->
                        val bmp = remember(en.id) { ImageUtils.base64ABitmap(en.fotoBase64) }
                        ElevatedCard(Modifier.fillMaxWidth().animateItem()) {
                            Row(Modifier.padding(12.dp)) {
                                if (bmp != null) Image(bmp.asImageBitmap(), "Foto entrega ${en.id}",
                                    Modifier.size(84.dp).clip(MaterialTheme.shapes.small), contentScale = ContentScale.Crop)
                                else Box(Modifier.size(84.dp).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center) { Icon(Icons.Outlined.HideImage, null) }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(if (en.exitosa) Icons.Outlined.CheckCircle else Icons.Outlined.Cancel, null,
                                            tint = if (en.exitosa) EstadoEntregado else EstadoCancelado, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Pedido #${en.pedidoId}", style = MaterialTheme.typography.labelLarge)
                                    }
                                    Text(en.pedidoDescripcion, style = MaterialTheme.typography.titleSmall)
                                    Text("${en.clienteNombre} · ${Formatos.fecha(en.fecha)}", style = MaterialTheme.typography.bodySmall)
                                    Text("Operador: ${en.operadorEmail}", style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    en.observacion?.let { Text("“$it”", style = MaterialTheme.typography.bodySmall) }
                                    Row {
                                        if (en.tieneUbicacion) TextButton(onClick = {
                                            val geo = Uri.parse("geo:${en.latitud},${en.longitud}?q=${en.latitud},${en.longitud}(Entrega ${en.id})")
                                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, geo)) }
                                        }) { Icon(Icons.Outlined.Map, null); Spacer(Modifier.width(4.dp)); Text("Ver en mapa") }
                                        if (usuario.rol.puede(Permiso.ELIMINAR_REGISTROS)) TextButton(onClick = { porEliminar = en }) {
                                            Text("Eliminar", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    porEliminar?.let { en ->
        DialogoConfirmar("Eliminar entrega", "El pedido #${en.pedidoId} volverá a estado Pendiente.",
            onConfirmar = { vm.eliminar(en); porEliminar = null }, onCancelar = { porEliminar = null })
    }
}
