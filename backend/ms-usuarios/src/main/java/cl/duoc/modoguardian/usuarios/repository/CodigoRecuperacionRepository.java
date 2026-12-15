package cl.duoc.modoguardian.usuarios.repository;

import cl.duoc.modoguardian.usuarios.entity.CodigoRecuperacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CodigoRecuperacionRepository extends JpaRepository<CodigoRecuperacion, Long> {
    Optional<CodigoRecuperacion> findTopByEmailIgnoreCaseAndCodigoOrderByIdDesc(String email, String codigo);
}
