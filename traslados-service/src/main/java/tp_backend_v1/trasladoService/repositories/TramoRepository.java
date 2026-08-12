package tp_backend_v1.trasladoService.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tp_backend_v1.trasladoService.models.EstadoTramo;
import tp_backend_v1.trasladoService.models.Tramo;

import java.util.Collection;
import java.util.Set;

public interface TramoRepository extends JpaRepository<Tramo, Long> {

    @Query("SELECT DISTINCT t.ruta.id_solicitud " + // Corregido: idContenedor -> id_solicitud
            "FROM Tramo t " +
            "WHERE t.deposito_destino.id_deposito = :idDeposito " +
            "  AND t.estado_tramo = :estadoFinalizado")
    Set<Long> findContenedoresLlegados(
            @Param("idDeposito") Long idDeposito,
            @Param("estadoFinalizado") EstadoTramo estadoFinalizado
    );

    @Query("SELECT DISTINCT t.ruta.id_solicitud " + // Corregido: idContenedor -> id_solicitud
            "FROM Tramo t " +
            "WHERE t.deposito_origen.id_deposito = :idDeposito " +
            "  AND t.estado_tramo IN :estadosSalida")
    Set<Long> findContenedoresSalidos(
            @Param("idDeposito") Long idDeposito,
            @Param("estadosSalida") Collection<EstadoTramo> estadosSalida
    );

}
