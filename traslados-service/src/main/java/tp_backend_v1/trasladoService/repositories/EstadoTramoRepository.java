package tp_backend_v1.trasladoService.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tp_backend_v1.trasladoService.models.EstadoTramo;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EstadoTramoRepository extends JpaRepository<EstadoTramo, Long> {
    Optional<EstadoTramo> findByNombre(String nombre);

    // Útil si quieres traer varios estados a la vez (p. ej., "Asignado" e "Iniciado")
    List<EstadoTramo> findByNombreIn(Collection<String> nombres);
}