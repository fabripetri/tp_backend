package tp_backend_v1.solicitudesService.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp_backend_v1.solicitudesService.models.Tarifa;

@Repository
public interface TarifaRepository extends JpaRepository<Tarifa, Long> {
}
