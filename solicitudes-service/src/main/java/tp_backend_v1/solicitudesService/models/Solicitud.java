package tp_backend_v1.solicitudesService.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity(name = "Solicitud")
@Table(name = "SOLICITUDES")
@Getter
@Setter
@NoArgsConstructor
public class Solicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_SOLICITUD")
    private Long id_solicitud;

    @Column(name = "ID_CLIENTE")
    private Long fk_cliente;

    @Column(name = "ID_TARIFA")
    private Long fk_tarifa;

    @Column(name = "ID_CONTENEDOR")
    private Long fk_contenedor;

    @Column(name = "COSTO_ESTIMADO")
    private Double costo_estimado;

    @Column(name = "COSTO_FINAL")
    private Double costo_final;

    @Column(name = "TIEMPO_ESTIMADO")
    private Double tiempo_estimado;

    @Column(name = "TIEMPO_REAL")
    private Double tiempo_real;

    @Column(name = "LATITUD_ORIGEN", nullable = false)
    private String latitudOrigen;

    @Column(name = "LONGITUD_ORIGEN", nullable = false)
    private String longitudOrigen;

    @Column(name = "LATITUD_DESTINO", nullable = false)
    private String latitudDestino;

    @Column(name = "LONGITUD_DESTINO", nullable = false)
    private String longitudDestino;
}
