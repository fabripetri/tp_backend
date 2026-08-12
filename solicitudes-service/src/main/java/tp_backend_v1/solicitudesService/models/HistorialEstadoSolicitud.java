package tp_backend_v1.solicitudesService.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;


@Entity (name = "Historial_estado_solicitud")
@Table (name = "HISTORIAL_ESTADOS_SOLICITUDES")
@Getter
@Setter
@NoArgsConstructor
public class HistorialEstadoSolicitud {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_HISTORIAL_ESTADO_SOLICITUD")
    private Long id_historial_estado_solicitud;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_ESTADO_SOLICITUD", nullable = false)
    private EstadoSolicitud estadoSolicitud;

    @JoinColumn(name = "ID_SOLICITUD", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private Solicitud solicitud;

    @Column(name = "FECHA_INICIO", nullable = false)
    private LocalDateTime fecha_inicio;

    @Column(name = "FECHA_FIN")
    private LocalDateTime fecha_fin;

    @Column(name = "DESCRIPCION")
    private String descripcion;

    @Column(name = "NOMBRE", nullable = false)
    private String nombre;


}
