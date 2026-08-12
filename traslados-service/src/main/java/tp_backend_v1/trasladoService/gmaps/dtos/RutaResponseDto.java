package tp_backend_v1.trasladoService.gmaps.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RutaResponseDto {
    private String distanciaTexto;
    private long distanciaMetros;
    private String duracionTexto;
    private long duracionSegundos;
    private String origenDireccion;
    private String destinoDireccion;
}
