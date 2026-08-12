package tp_backend_v1.trasladoService.gmaps.dtos;

import lombok.Data;
import java.util.List;

@Data
public class RutaRequestDto {
    private double origenLat;
    private double origenLng;
    private double destinoLat;
    private double destinoLng;
    private String modo;
    private List<WaypointDto> waypoints; // Lista de puntos intermedios (depósitos)
}
