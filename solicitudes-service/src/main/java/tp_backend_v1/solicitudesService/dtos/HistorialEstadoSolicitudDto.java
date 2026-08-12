package tp_backend_v1.solicitudesService.dtos;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Setter
@Getter
public class HistorialEstadoSolicitudDto {
    private String nombre_estado;
    private Long id_solicitud;
    private String fecha_inicio;
    private String descripcion;
    private String fecha_fin;
}
