package tp_backend_v1.trasladoService.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tp_backend_v1.trasladoService.models.Deposito;

public interface DepositoRepository extends JpaRepository<Deposito, Long> {
}
