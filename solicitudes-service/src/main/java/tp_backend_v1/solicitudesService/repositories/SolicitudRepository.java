package tp_backend_v1.solicitudesService.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tp_backend_v1.solicitudesService.models.Solicitud;

import java.util.Optional;

@Repository
public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {

    // Opción A: Usando JPQL (Recomendada)
    // Asumiendo que en tu clase Solicitud.java el campo se llama 'fk_contenedor'
    @Query("SELECT s FROM Solicitud s WHERE s.fk_contenedor = :idContenedor")
    Optional<Solicitud> buscarPorIdContenedor(@Param("idContenedor") Long idContenedor);
}
