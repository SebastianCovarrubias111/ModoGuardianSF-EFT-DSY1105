package cl.duoc.modoguardian.operaciones.repository;

import cl.duoc.modoguardian.operaciones.entity.EstadoPedido;
import cl.duoc.modoguardian.operaciones.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findAllByOrderByIdDesc();
    List<Pedido> findByEstadoOrderByIdDesc(EstadoPedido estado);
    List<Pedido> findByClienteEmailIgnoreCaseOrderByIdDesc(String email);
    boolean existsByClienteId(Long clienteId);
    long countByEstado(EstadoPedido estado);
}
