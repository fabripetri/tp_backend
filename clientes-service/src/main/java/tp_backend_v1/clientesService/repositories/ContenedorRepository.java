package tp_backend_v1.clientesService.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tp_backend_v1.clientesService.models.Contenedor;

import java.util.List;

@Repository
public interface ContenedorRepository extends JpaRepository<Contenedor, Long> {
    // Usamos JPQL explícito porque la entidad Cliente usa el campo id_cliente (snake_case)
    // y un método derivado con "IdCliente" intentaría resolver una propiedad inexistente.
    @Query("SELECT c FROM CONTENEDOR c WHERE c.cliente.id_cliente = :clienteId")
    List<Contenedor> findByClienteIdCliente(@Param("clienteId") Long clienteId);
}
