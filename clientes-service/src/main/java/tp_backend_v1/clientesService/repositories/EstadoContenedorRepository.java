package tp_backend_v1.clientesService.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp_backend_v1.clientesService.models.EstadoContenedor;

import java.util.Optional;

@Repository
public interface EstadoContenedorRepository extends JpaRepository<EstadoContenedor, Long> {

    // --- ¡CAMBIO AQUÍ! ---
    // El método se llama 'findByEstado' para coincidir con el campo 'estado'
    Optional<EstadoContenedor> findByEstado(String estado);

    Optional<EstadoContenedor> findByEstadoIgnoreCase(String nombreEstado);
}
