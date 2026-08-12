package tp_backend_v1.trasladoService.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import tp_backend_v1.trasladoService.models.Camion;

public interface CamionRepository extends JpaRepository<Camion, Long>,
        JpaSpecificationExecutor<Camion> { // <-- 2. Añade esto
}