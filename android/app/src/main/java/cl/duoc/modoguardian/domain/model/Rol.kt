package cl.duoc.modoguardian.domain.model

/** Acciones que la app controla según el rol del usuario. */
enum class Permiso {
    VER_RESUMEN,
    VER_CLIENTES, GESTIONAR_CLIENTES,
    VER_PEDIDOS, GESTIONAR_PEDIDOS, CAMBIAR_ESTADO_PEDIDO,
    VER_MIS_PEDIDOS,
    VER_ENTREGAS, REGISTRAR_ENTREGA,
    VER_USUARIOS, GESTIONAR_USUARIOS,
    ELIMINAR_REGISTROS
}

/**
 * Cuatro roles con privilegios diferenciados. Cada constante sobrescribe [permisos]
 * (polimorfismo sobre una clase enum abstracta).
 */
enum class Rol(val etiqueta: String) {
    ADMIN("Administrador") {
        override val permisos = Permiso.entries.toSet() - Permiso.VER_MIS_PEDIDOS
    },
    SUPERVISOR("Supervisor") {
        override val permisos = setOf(
            Permiso.VER_RESUMEN, Permiso.VER_CLIENTES, Permiso.GESTIONAR_CLIENTES,
            Permiso.VER_PEDIDOS, Permiso.GESTIONAR_PEDIDOS, Permiso.CAMBIAR_ESTADO_PEDIDO,
            Permiso.VER_ENTREGAS, Permiso.VER_USUARIOS
        )
    },
    OPERADOR("Operador") {
        override val permisos = setOf(
            Permiso.VER_RESUMEN, Permiso.VER_CLIENTES, Permiso.VER_PEDIDOS,
            Permiso.CAMBIAR_ESTADO_PEDIDO, Permiso.VER_ENTREGAS, Permiso.REGISTRAR_ENTREGA
        )
    },
    CLIENTE("Cliente") {
        override val permisos = setOf(Permiso.VER_MIS_PEDIDOS)
    };

    abstract val permisos: Set<Permiso>

    fun puede(permiso: Permiso): Boolean = permiso in permisos

    companion object {
        fun desde(valor: String?): Rol = entries.firstOrNull { it.name.equals(valor, ignoreCase = true) } ?: CLIENTE
    }
}
