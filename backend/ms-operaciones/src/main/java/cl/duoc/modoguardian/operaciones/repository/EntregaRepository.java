package cl.duoc.modoguardian.operaciones.repository;

import cl.duoc.modoguardian.operaciones.entity.Entrega;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EntregaRepository extends JpaRepository<Entrega, Long> {
    List<Entrega> findAllByOrderByIdDesc();
    boolean existsByPedidoId(Long pedidoId);
}
