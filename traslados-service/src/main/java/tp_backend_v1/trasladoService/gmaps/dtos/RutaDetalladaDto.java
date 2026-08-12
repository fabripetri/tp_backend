package tp_backend_v1.trasladoService.gmaps.dtos;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class RutaDetalladaDto {
    private long distanciaTotalMetros;
    private long duracionTotalSegundos;
    private String polylineGeneral;
    private List<Integer> waypointOrder;
    private List<TramoGmapsDto> tramos;
}
