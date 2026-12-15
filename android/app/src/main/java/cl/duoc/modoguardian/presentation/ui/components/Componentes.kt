package cl.duoc.modoguardian.presentation.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cl.duoc.modoguardian.domain.model.EstadoPedido
import cl.duoc.modoguardian.presentation.ui.theme.*

/** Logotipo propio: escudo con check, dibujado con Canvas (escala sin perder calidad). */
@Composable
fun LogoGuardian(modifier: Modifier = Modifier, tamano: Dp = 96.dp, colorEscudo: Color = Indigo60, colorCheck: Color = Teal60) {
    Canvas(modifier.size(tamano)) {
        val w = size.width
        val h = size.height
        val escudo = Path().apply {
            moveTo(w * 0.5f, h * 0.04f)
            lineTo(w * 0.9f, h * 0.2f)
            cubicTo(w * 0.9f, h * 0.6f, w * 0.72f, h * 0.84f, w * 0.5f, h * 0.96f)
            cubicTo(w * 0.28f, h * 0.84f, w * 0.1f, h * 0.6f, w * 0.1f, h * 0.2f)
            close()
        }
        drawPath(escudo, Brush.linearGradient(listOf(colorEscudo, Violet60), Offset.Zero, Offset(w, h)))
        val check = Path().apply {
            moveTo(w * 0.32f, h * 0.5f)
            lineTo(w * 0.45f, h * 0.63f)
            lineTo(w * 0.69f, h * 0.38f)
        }
        drawPath(check, colorCheck, style = Stroke(width = w * 0.08f, cap = StrokeCap.Round))
    }
}

/** Encabezado con degradado usado en login, registro y recuperación. */
@Composable
fun EncabezadoMarca(titulo: String, subtitulo: String) {
    val pulso = rememberInfiniteTransition(label = "pulso")
    val escala by pulso.animateFloat(1f, 1.06f, infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "escala")
    Column(
        Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Indigo20, Indigo40)), RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .padding(top = 48.dp, bottom = 32.dp, start = 24.dp, end = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LogoGuardian(Modifier.size((72 * escala).dp), tamano = (72 * escala).dp)
        Spacer(Modifier.height(12.dp))
        Text(titulo, style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = Indigo90, textAlign = TextAlign.Center)
    }
}

/** Campo de texto con ícono, mensaje de error animado y borde rojo cuando hay error. */
@Composable
fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    icono: ImageVector,
    error: String? = null,
    modifier: Modifier = Modifier,
    teclado: KeyboardType = KeyboardType.Text,
    accionIme: ImeAction = ImeAction.Next,
    habilitado: Boolean = true,
    lineas: Int = 1,
    ayuda: String? = null
) {
    Column(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            label = { Text(etiqueta) },
            leadingIcon = { Icon(icono, contentDescription = null) },
            trailingIcon = if (error != null) ({ Icon(Icons.Outlined.ErrorOutline, "Error", tint = MaterialTheme.colorScheme.error) }) else null,
            isError = error != null,
            enabled = habilitado,
            singleLine = lineas == 1,
            minLines = lineas,
            keyboardOptions = KeyboardOptions(keyboardType = teclado, imeAction = accionIme),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )
        MensajeCampo(error, ayuda)
    }
}

@Composable
fun CampoPassword(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    error: String? = null,
    accionIme: ImeAction = ImeAction.Next,
    ayuda: String? = null
) {
    var visible by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            label = { Text(etiqueta) },
            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { visible = !visible }) {
                    Icon(if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (visible) "Ocultar contraseña" else "Mostrar contraseña")
                }
            },
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            isError = error != null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = accionIme),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )
        MensajeCampo(error, ayuda)
    }
}

@Composable
private fun MensajeCampo(error: String?, ayuda: String?) {
    AnimatedVisibility(error != null, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
        Text(error.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp))
    }
    if (error == null && ayuda != null) {
        Text(ayuda, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp))
    }
}

/** Botón principal con indicador de carga integrado. */
@Composable
fun BotonPrincipal(texto: String, onClick: () -> Unit, cargando: Boolean = false, icono: ImageVector? = null, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        enabled = !cargando,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth().height(52.dp)
    ) {
        if (cargando) {
            CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
            Spacer(Modifier.width(12.dp))
            Text("Procesando...")
        } else {
            icono?.let { Icon(it, null); Spacer(Modifier.width(8.dp)) }
            Text(texto)
        }
    }
}

/** Banner de error/éxito visible dentro del formulario. */
@Composable
fun BannerMensaje(mensaje: String?, esError: Boolean = true) {
    AnimatedVisibility(mensaje != null, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
        val fondo = if (esError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer
        val texto = if (esError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
        Row(
            Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(fondo).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(if (esError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle, null, tint = texto)
            Spacer(Modifier.width(10.dp))
            Text(mensaje.orEmpty(), color = texto, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun VistaCargando(texto: String = "Cargando...") {
    Column(Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text(texto, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun VistaVacia(titulo: String, detalle: String, icono: ImageVector = Icons.Outlined.Inbox, accion: (@Composable () -> Unit)? = null) {
    Column(Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.size(88.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            Icon(icono, null, Modifier.size(44.dp), tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(16.dp))
        Text(titulo, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Text(detalle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        accion?.let { Spacer(Modifier.height(16.dp)); it() }
    }
}

@Composable
fun VistaError(mensaje: String, onReintentar: () -> Unit) {
    VistaVacia("No se pudo cargar", mensaje, Icons.Outlined.CloudOff) {
        OutlinedButton(onClick = onReintentar) { Icon(Icons.Outlined.Refresh, null); Spacer(Modifier.width(8.dp)); Text("Reintentar") }
    }
}

fun colorEstado(e: EstadoPedido): Color = when (e) {
    EstadoPedido.PENDIENTE -> EstadoPendiente
    EstadoPedido.EN_RUTA -> EstadoEnRuta
    EstadoPedido.ENTREGADO -> EstadoEntregado
    EstadoPedido.CANCELADO -> EstadoCancelado
}

@Composable
fun ChipEstado(estado: EstadoPedido) {
    val color = colorEstado(estado)
    Text(
        estado.etiqueta,
        color = color,
        fontWeight = FontWeight.SemiBold,
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.15f)).padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
fun Avatar(iniciales: String, tamano: Dp = 44.dp) {
    Box(
        Modifier.size(tamano).clip(CircleShape).background(Brush.linearGradient(listOf(Indigo60, Violet60))),
        contentAlignment = Alignment.Center
    ) {
        Text(iniciales, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun DialogoConfirmar(titulo: String, texto: String, confirmar: String = "Eliminar", onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancelar,
        icon = { Icon(Icons.Outlined.WarningAmber, null, tint = MaterialTheme.colorScheme.error) },
        title = { Text(titulo) },
        text = { Text(texto) },
        confirmButton = {
            TextButton(onClick = onConfirmar, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text(confirmar) }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}

/** Muestra un Snackbar cuando llega un mensaje y avisa al ViewModel que ya se mostró. */
@Composable
fun EfectoSnackbar(mensaje: String?, host: SnackbarHostState, onMostrado: () -> Unit) {
    LaunchedEffect(mensaje) {
        if (mensaje != null) {
            host.showSnackbar(mensaje, withDismissAction = true)
            onMostrado()
        }
    }
}
