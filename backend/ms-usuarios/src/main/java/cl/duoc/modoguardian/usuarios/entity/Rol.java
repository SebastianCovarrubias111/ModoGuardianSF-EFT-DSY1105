package cl.duoc.modoguardian.usuarios.entity;

/**
 * Cuatro roles con privilegios diferenciados.
 * ADMIN: control total (usuarios, roles, eliminar registros).
 * SUPERVISOR: gestiona clientes y pedidos, consulta usuarios y entregas.
 * OPERADOR: consulta pedidos y registra entregas (foto + GPS).
 * CLIENTE: consulta sus propios pedidos y su perfil.
 */
public enum Rol {
    ADMIN, SUPERVISOR, OPERADOR, CLIENTE
}
