package tp_backend_v1.solicitudesService.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tp_backend_v1.solicitudesService.models.HistorialEstadoSolicitud;

import java.util.List;

public interface HistorialEstadoSolicitudRepository extends JpaRepository<HistorialEstadoSolicitud, Long>
{
    @Query(value = "SELECT * FROM HISTORIAL_ESTADOS_SOLICITUDES WHERE ID_SOLICITUD = :solicitudId ORDER BY FECHA_INICIO ASC", nativeQuery = true)
    List<HistorialEstadoSolicitud> findBySolicitudId(@Param("solicitudId") Long solicitudId);

    // Último cambio de estado por solicitud (ordenado por fecha de inicio descendente)
    @Query(value = "SELECT * FROM HISTORIAL_ESTADOS_SOLICITUDES WHERE ID_SOLICITUD = :solicitudId ORDER BY FECHA_INICIO DESC LIMIT 1", nativeQuery = true)
    HistorialEstadoSolicitud findUltimoPorSolicitud(@Param("solicitudId") Long solicitudId);

}
