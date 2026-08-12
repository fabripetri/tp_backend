package tp_backend_v1.clientesService.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tp_backend_v1.clientesService.models.Cliente;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByEmail(String email);
}
