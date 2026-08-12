package tp_backend_v1.solicitudesService.dtos;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Setter
@Builder
@Getter

public class ActualizarFinalizacionDto {
    private Double tiempo_real;
    private Double costo_final;
}
