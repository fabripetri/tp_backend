package tp_backend_v1.trasladoService.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tp_backend_v1.trasladoService.models.Ruta;

import java.util.List;
import java.util.Optional;

public interface RutaRepository extends JpaRepository<Ruta, Long> {
    // Usamos JPQL explícito porque el atributo del entity se llama "id_solicitud" (con guión bajo),
    // y los métodos derivados de Spring Data esperan nombres de propiedades en camelCase.
    @Query("SELECT r FROM Ruta r WHERE r.id_solicitud = :idSolicitud")
    List<Ruta> findAllByIdSolicitud(@Param("idSolicitud") Long idSolicitud);

    @Query("SELECT r FROM Ruta r WHERE r.id_solicitud = :idSolicitud AND r.es_definitiva = :esDefinitiva")
    Optional<Ruta> findByIdSolicitudAndDefinitiva(@Param("idSolicitud") Long idSolicitud, @Param("esDefinitiva") boolean esDefinitiva);
}
