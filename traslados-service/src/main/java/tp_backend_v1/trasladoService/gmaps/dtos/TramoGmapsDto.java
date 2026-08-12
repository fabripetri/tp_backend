package tp_backend_v1.trasladoService.gmaps.dtos;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TramoGmapsDto {
    private long distanciaMetros;
    private long duracionSegundos;
    private String direccionInicio;
    private String direccionFin;
    private LocationDto latLngInicio;
    private LocationDto latLngFin;
}
