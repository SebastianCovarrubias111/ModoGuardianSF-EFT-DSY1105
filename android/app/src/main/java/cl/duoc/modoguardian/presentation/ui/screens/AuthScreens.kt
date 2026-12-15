package cl.duoc.modoguardian.presentation.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.modoguardian.presentation.ui.components.*
import cl.duoc.modoguardian.presentation.ui.theme.Indigo20
import cl.duoc.modoguardian.presentation.ui.theme.Indigo40
import cl.duoc.modoguardian.presentation.ui.theme.Indigo90
import cl.duoc.modoguardian.presentation.viewmodel.*

/** Pantalla de bienvenida animada mientras se restaura la sesión desde Room. */
@Composable
fun SplashScreen() {
    val aparicion = remember { Animatable(0f) }
    LaunchedEffect(Unit) { aparicion.animateTo(1f, tween(700, easing = FastOutSlowInEasing)) }
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Indigo20, Indigo40))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.alpha(aparicion.value).scale(0.8f + 0.2f * aparicion.value)) {
            LogoGuardian(tamano = 120.dp)
            Spacer(Modifier.height(16.dp))
            Text("Modo Guardián", style = MaterialTheme.typography.headlineLarge, color = Color.White)
            Text("Gestión de pedidos y entregas", color = Indigo90)
            Spacer(Modifier.height(32.dp))
            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(28.dp))
        }
    }
}

@Composable
private fun ContenedorAuth(titulo: String, subtitulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).imePadding()) {
        EncabezadoMarca(titulo, subtitulo)
        Column(
            Modifier.fillMaxWidth().widthIn(max = 520.dp).align(Alignment.CenterHorizontally).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = contenido
        )
    }
}

@Composable
fun LoginScreen(vm: LoginViewModel, onRegistro: () -> Unit, onRecuperar: () -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    ContenedorAuth("Modo Guardián", "Inicia sesión para gestionar tus pedidos y entregas") {
        Text("Iniciar sesión", style = MaterialTheme.typography.titleLarge)
        BannerMensaje(ui.error)
        CampoTexto(ui.email, vm::onEmail, "Correo electrónico", Icons.Outlined.Email, ui.errorEmail, teclado = KeyboardType.Email)
        CampoPassword(ui.password, vm::onPassword, "Contraseña", ui.errorPassword, accionIme = ImeAction.Done)
        TextButton(onClick = onRecuperar, modifier = Modifier.align(Alignment.End)) { Text("¿Olvidaste tu contraseña?") }
        BotonPrincipal("Ingresar", vm::ingresar, ui.cargando, Icons.AutoMirrored.Outlined.Login)
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text("¿No tienes cuenta?")
            TextButton(onClick = onRegistro) { Text("Regístrate", fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun RegistroScreen(vm: RegistroViewModel, onVolver: () -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    ContenedorAuth("Crear cuenta", "Las cuentas nuevas se crean con rol Cliente") {
        BannerMensaje(ui.error)
        CampoTexto(ui.nombre, vm::onNombre, "Nombre completo", Icons.Outlined.Person, ui.errores["nombre"])
        CampoTexto(ui.email, vm::onEmail, "Correo electrónico", Icons.Outlined.Email, ui.errores["email"], teclado = KeyboardType.Email)
        CampoTexto(ui.telefono, vm::onTelefono, "Teléfono (opcional)", Icons.Outlined.Phone, ui.errores["telefono"], teclado = KeyboardType.Phone)
        CampoPassword(ui.password, vm::onPassword, "Contraseña", ui.errores["password"], ayuda = "Mínimo 8 caracteres, con mayúscula, minúscula y número")
        CampoPassword(ui.confirmacion, vm::onConfirmacion, "Confirmar contraseña", ui.errores["confirmacion"], ImeAction.Done)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(ui.aceptaTerminos, vm::onTerminos)
            Text("Acepto los términos y la política de privacidad",
                color = if (ui.errores["terminos"] != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
        }
        BotonPrincipal("Crear cuenta", vm::registrar, ui.cargando, Icons.Outlined.PersonAdd)
        TextButton(onClick = onVolver, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, null); Spacer(Modifier.width(6.dp)); Text("Ya tengo cuenta")
        }
    }
}

@Composable
fun RecuperarScreen(vm: RecuperarViewModel, onVolver: () -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    ContenedorAuth("Recuperar contraseña", "Te enviaremos un código de 6 dígitos") {
        BannerMensaje(ui.error)
        AnimatedContent(
            targetState = ui.paso,
            transitionSpec = { (slideInHorizontally { it } + fadeIn()) togetherWith (slideOutHorizontally { -it } + fadeOut()) },
            label = "pasos"
        ) { paso ->
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                when (paso) {
                    PasoRecuperacion.SOLICITAR -> {
                        Text("Paso 1 de 2: ingresa el correo de tu cuenta", style = MaterialTheme.typography.titleMedium)
                        CampoTexto(ui.email, vm::onEmail, "Correo electrónico", Icons.Outlined.Email, ui.errores["email"],
                            teclado = KeyboardType.Email, accionIme = ImeAction.Done)
                        BotonPrincipal("Enviar código", vm::solicitarCodigo, ui.cargando, Icons.Outlined.Send)
                    }
                    PasoRecuperacion.RESTABLECER -> {
                        Text("Paso 2 de 2: ingresa el código y tu nueva contraseña", style = MaterialTheme.typography.titleMedium)
                        BannerMensaje(ui.mensaje, esError = false)
                        ui.codigoInformado?.let {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                                Text("Entorno de prueba (sin servidor de correo): tu código es $it",
                                    Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        CampoTexto(ui.codigo, vm::onCodigo, "Código de 6 dígitos", Icons.Outlined.Pin, ui.errores["codigo"], teclado = KeyboardType.Number)
                        CampoPassword(ui.password, vm::onPassword, "Nueva contraseña", ui.errores["password"])
                        CampoPassword(ui.confirmacion, vm::onConfirmacion, "Confirmar contraseña", ui.errores["confirmacion"], ImeAction.Done)
                        BotonPrincipal("Cambiar contraseña", vm::restablecer, ui.cargando, Icons.Outlined.LockReset)
                        TextButton(onClick = vm::volver) { Text("Usar otro correo") }
                    }
                    PasoRecuperacion.LISTO -> {
                        VistaVacia("¡Listo!", ui.mensaje ?: "Contraseña actualizada", Icons.Outlined.TaskAlt) {
                            Button(onClick = onVolver) { Text("Ir a iniciar sesión") }
                        }
                    }
                }
            }
        }
        if (ui.paso != PasoRecuperacion.LISTO) {
            TextButton(onClick = onVolver, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, null); Spacer(Modifier.width(6.dp)); Text("Volver al inicio de sesión")
            }
        }
    }
}
