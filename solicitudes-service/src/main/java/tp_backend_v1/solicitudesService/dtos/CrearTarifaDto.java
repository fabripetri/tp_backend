package tp_backend_v1.solicitudesService.dtos;

import lombok.Data;

@Data
public class CrearTarifaDto {
    private Long id_Tarifa;
    private double valor_km;
    private double valor_lts_combustible;
}
