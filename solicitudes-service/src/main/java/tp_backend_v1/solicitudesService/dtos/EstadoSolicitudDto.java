package tp_backend_v1.solicitudesService.dtos;

import lombok.Data;

@Data
public class EstadoSolicitudDto {
    private Long idEstado;
    private String nombre;
    private String descripcion;
}
