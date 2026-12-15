package cl.duoc.modoguardian.operaciones.service;

import java.util.List;

/**
 * Contrato genérico CRUD. ClienteService y PedidoService lo implementan (polimorfismo):
 * los controladores dependen de la abstracción y no de la implementación concreta.
 */
public interface CrudService<REQ, RES> {
    List<RES> listar();
    RES obtener(Long id);
    RES crear(REQ request, String usuario);
    RES actualizar(Long id, REQ request);
    void eliminar(Long id);
}
