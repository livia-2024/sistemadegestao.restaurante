package lanchonete.demo.database.repository;

import lanchonete.demo.database.model.Mesa;
import lanchonete.demo.database.model.StatusMesa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MesaRepository extends JpaRepository<Mesa, Long> {
    Optional<Mesa> findByNumeroMesaAndStatus(Integer numeroMesa, StatusMesa status);
    boolean existsByNumeroMesaAndStatus(Integer numeroMesa, StatusMesa status);
}