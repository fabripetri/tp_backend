package tp_backend_v1.trasladoService.dtos;
import lombok.Data;
import java.util.List;

@Data
public class RutaDto {
    private Long id_ruta;
    private Long id_solicitud;
    private int cantidadDepositos;
    private int cantidadTramos;
    private Double latitudOrigen;
    private Double longitudOrigen;
    private Double latitudDestino;
    private Double longitudDestino;
    private Boolean es_definitiva;
    private Double tiempo_estimado;
    private Double tiempo_real;
    private Double costo_aproximado;
    private Double costo_real;
    private List<TramoDto> tramos;
}
