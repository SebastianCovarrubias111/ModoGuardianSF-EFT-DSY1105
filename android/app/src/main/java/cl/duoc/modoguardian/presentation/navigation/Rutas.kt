package cl.duoc.modoguardian.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector
import cl.duoc.modoguardian.domain.model.Permiso
import cl.duoc.modoguardian.domain.model.Rol

object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val RECUPERAR = "recuperar"
    const val INICIO = "inicio"
    const val PEDIDOS = "pedidos"
    const val PEDIDO_FORM = "pedido_form?id={id}"
    const val CLIENTES = "clientes"
    const val CLIENTE_FORM = "cliente_form?id={id}"
    const val ENTREGAS = "entregas"
    const val REGISTRAR_ENTREGA = "registrar_entrega/{pedidoId}"
    const val INDICADORES = "indicadores"
    const val PERFIL = "perfil"
    const val USUARIOS = "usuarios"

    fun pedidoForm(id: Long? = null) = if (id == null) "pedido_form" else "pedido_form?id=$id"
    fun clienteForm(id: Long? = null) = if (id == null) "cliente_form" else "cliente_form?id=$id"
    fun registrarEntrega(pedidoId: Long) = "registrar_entrega/$pedidoId"
}

/** Pestañas de la barra inferior. Solo se muestran las permitidas para el rol. */
enum class Pestana(val ruta: String, val etiqueta: String, val icono: ImageVector, val permisos: Set<Permiso>) {
    INICIO(Rutas.INICIO, "Inicio", Icons.Outlined.Home, emptySet()),
    PEDIDOS(Rutas.PEDIDOS, "Pedidos", Icons.Outlined.Inventory2, setOf(Permiso.VER_PEDIDOS, Permiso.VER_MIS_PEDIDOS)),
    CLIENTES(Rutas.CLIENTES, "Clientes", Icons.Outlined.Groups, setOf(Permiso.VER_CLIENTES)),
    INDICADORES(Rutas.INDICADORES, "Indicadores", Icons.Outlined.QueryStats, emptySet()),
    PERFIL(Rutas.PERFIL, "Perfil", Icons.Outlined.AccountCircle, emptySet());

    fun visiblePara(rol: Rol): Boolean = permisos.isEmpty() || permisos.any { rol.puede(it) }

    companion object {
        fun para(rol: Rol): List<Pestana> = entries.filter { it.visiblePara(rol) }
    }
}
