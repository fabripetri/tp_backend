package tp_backend_v1.solicitudesService.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tp_backend_v1.solicitudesService.models.EstadoSolicitud;

import java.util.Optional; // <--- No olvides importar esto

public interface EstadoSolicitudRepository extends JpaRepository<EstadoSolicitud, Long> {

    // Cambiamos el retorno a Optional<EstadoSolicitud>
    Optional<EstadoSolicitud> findByNombre(String nombre);
}