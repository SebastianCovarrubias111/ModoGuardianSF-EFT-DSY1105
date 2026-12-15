package cl.duoc.modoguardian.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.duoc.modoguardian.AppContainer
import cl.duoc.modoguardian.domain.model.Permiso
import cl.duoc.modoguardian.domain.model.Usuario
import cl.duoc.modoguardian.presentation.ui.screens.*
import cl.duoc.modoguardian.presentation.viewmodel.*

private const val DURACION = 350

/** Raíz de la navegación: decide entre el flujo de autenticación y la app según la sesión guardada en Room. */
@Composable
fun AppNavigation(container: AppContainer, fabrica: ViewModelProvider.Factory) {
    val sesionVm: SesionViewModel = viewModel(factory = fabrica)
    val estado by sesionVm.estado.collectAsStateWithLifecycle()

    Crossfade(targetState = estado, animationSpec = tween(500), label = "sesion") { e ->
        when (e) {
            EstadoSesion.Verificando -> SplashScreen()
            EstadoSesion.SinSesion -> FlujoAutenticacion(fabrica)
            is EstadoSesion.Activa -> FlujoPrincipal(e.usuario, container, fabrica, sesionVm::cerrarSesion)
        }
    }
}

@Composable
private fun FlujoAutenticacion(fabrica: ViewModelProvider.Factory) {
    val nav = rememberNavController()
    NavHost(
        nav, startDestination = Rutas.LOGIN,
        enterTransition = { slideIntoContainer(SlideDirection.Start, tween(DURACION)) + fadeIn(tween(DURACION)) },
        exitTransition = { fadeOut(tween(DURACION)) },
        popEnterTransition = { fadeIn(tween(DURACION)) },
        popExitTransition = { slideOutOfContainer(SlideDirection.End, tween(DURACION)) + fadeOut(tween(DURACION)) }
    ) {
        composable(Rutas.LOGIN) {
            LoginScreen(viewModel(factory = fabrica), onRegistro = { nav.navigate(Rutas.REGISTRO) }, onRecuperar = { nav.navigate(Rutas.RECUPERAR) })
        }
        composable(Rutas.REGISTRO) { RegistroScreen(viewModel(factory = fabrica), onVolver = { nav.popBackStack() }) }
        composable(Rutas.RECUPERAR) { RecuperarScreen(viewModel(factory = fabrica), onVolver = { nav.popBackStack() }) }
    }
}

/** Navega entre pestañas sin apilar pantallas repetidas. */
private fun NavHostController.irAPestana(ruta: String) {
    if (Pestana.entries.any { it.ruta == ruta }) {
        navigate(ruta) {
            popUpTo(Rutas.INICIO) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    } else navigate(ruta)
}

@Composable
private fun FlujoPrincipal(usuario: Usuario, container: AppContainer, fabrica: ViewModelProvider.Factory, onCerrarSesion: () -> Unit) {
    val nav = rememberNavController()
    val navegar: (String) -> Unit = { nav.irAPestana(it) }
    val volver: () -> Unit = { nav.popBackStack() }
    val rol = usuario.rol

    NavHost(
        nav, startDestination = Rutas.INICIO,
        enterTransition = { fadeIn(tween(DURACION)) + slideIntoContainer(SlideDirection.Up, tween(DURACION)) { it / 12 } },
        exitTransition = { fadeOut(tween(DURACION / 2)) },
        popEnterTransition = { fadeIn(tween(DURACION)) },
        popExitTransition = { fadeOut(tween(DURACION / 2)) + slideOutOfContainer(SlideDirection.Down, tween(DURACION)) { it / 12 } }
    ) {
        composable(Rutas.INICIO) { InicioScreen(usuario, viewModel(factory = fabrica), navegar) }
        composable(Rutas.PEDIDOS) { PedidosScreen(usuario, viewModel(factory = fabrica), navegar) }
        composable(Rutas.INDICADORES) { IndicadoresScreen(usuario, viewModel(factory = fabrica), navegar) }
        composable(Rutas.PERFIL) { PerfilScreen(usuario, viewModel(factory = fabrica), navegar, onCerrarSesion) }

        composable(Rutas.CLIENTES) {
            ConPermiso(rol.puede(Permiso.VER_CLIENTES), volver) { ClientesScreen(usuario, viewModel(factory = fabrica), navegar) }
        }
        composable(Rutas.CLIENTE_FORM, arguments = listOf(navArgument("id") { type = NavType.StringType; nullable = true })) { e ->
            ConPermiso(rol.puede(Permiso.GESTIONAR_CLIENTES), volver) {
                ClienteFormScreen(e.arguments?.getString("id")?.toLongOrNull(), viewModel(factory = fabrica), volver)
            }
        }
        composable(Rutas.PEDIDO_FORM, arguments = listOf(navArgument("id") { type = NavType.StringType; nullable = true })) { e ->
            ConPermiso(rol.puede(Permiso.GESTIONAR_PEDIDOS), volver) {
                PedidoFormScreen(e.arguments?.getString("id")?.toLongOrNull(), viewModel(factory = fabrica), volver)
            }
        }
        composable(Rutas.REGISTRAR_ENTREGA, arguments = listOf(navArgument("pedidoId") { type = NavType.LongType })) { e ->
            ConPermiso(rol.puede(Permiso.REGISTRAR_ENTREGA), volver) {
                RegistrarEntregaScreen(e.arguments?.getLong("pedidoId") ?: 0L, viewModel(factory = fabrica), container.locationHelper, volver)
            }
        }
        composable(Rutas.ENTREGAS) {
            ConPermiso(rol.puede(Permiso.VER_ENTREGAS), volver) { EntregasScreen(usuario, viewModel(factory = fabrica), volver) }
        }
        composable(Rutas.USUARIOS) {
            ConPermiso(rol.puede(Permiso.VER_USUARIOS), volver) { UsuariosScreen(usuario, viewModel(factory = fabrica), volver) }
        }
    }
}

/** Protege rutas: si el rol no tiene permiso, vuelve atrás (defensa extra además del backend). */
@Composable
private fun ConPermiso(permitido: Boolean, volver: () -> Unit, contenido: @Composable () -> Unit) {
    if (permitido) contenido() else LaunchedEffect(Unit) { volver() }
}
