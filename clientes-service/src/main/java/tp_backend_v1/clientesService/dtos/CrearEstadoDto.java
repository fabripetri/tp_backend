package tp_backend_v1.clientesService.dtos;

import lombok.Data;

@Data
public class CrearEstadoDto {
    private Long id_estado_contenedor;
    private String estado;
    private String descripcion;
}
