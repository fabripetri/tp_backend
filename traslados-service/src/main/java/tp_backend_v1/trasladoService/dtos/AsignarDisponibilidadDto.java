package tp_backend_v1.trasladoService.dtos;

import lombok.Data;

@Data
public class AsignarDisponibilidadDto {

    private Long camionId;
    private Boolean disponibilidad;
}
