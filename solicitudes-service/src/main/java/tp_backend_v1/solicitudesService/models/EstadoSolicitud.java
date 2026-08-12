package tp_backend_v1.solicitudesService.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity(name = "EstadoSolicitud")
@Table(name = "ESTADOS_SOLICITUDES")
@Getter
@Setter
@NoArgsConstructor


public class EstadoSolicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ESTADO_SOLICITUD")
    private Long id_estado_solicitud;

    @Column(name = "NOMBRE", nullable = false)
    private String nombre;

    @Column(name = "DESCRIPCION", nullable = false)
    private String descripcion;

}
