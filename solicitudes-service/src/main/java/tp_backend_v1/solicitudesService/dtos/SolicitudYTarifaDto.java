package tp_backend_v1.solicitudesService.dtos;

import lombok.Data;

@Data
public class SolicitudYTarifaDto {
    private SolicitudDto solicitudDto;
    private TarifaDto tarifaDto;
}
