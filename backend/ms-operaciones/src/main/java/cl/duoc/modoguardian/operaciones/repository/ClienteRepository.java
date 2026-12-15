package cl.duoc.modoguardian.operaciones.repository;

import cl.duoc.modoguardian.operaciones.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    boolean existsByRutIgnoreCase(String rut);
    boolean existsByRutIgnoreCaseAndIdNot(String rut, Long id);
    List<Cliente> findByNombreContainingIgnoreCaseOrderByNombre(String texto);
}
