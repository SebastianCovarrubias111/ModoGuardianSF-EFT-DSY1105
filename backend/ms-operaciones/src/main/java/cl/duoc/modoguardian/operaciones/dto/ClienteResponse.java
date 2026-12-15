package cl.duoc.modoguardian.operaciones.dto;

import cl.duoc.modoguardian.operaciones.entity.Cliente;

public record ClienteResponse(Long id, String nombre, String rut, String email, String telefono, String direccion) {
    public static ClienteResponse desde(Cliente c) {
        return new ClienteResponse(c.getId(), c.getNombre(), c.getRut(), c.getEmail(), c.getTelefono(), c.getDireccion());
    }
}
