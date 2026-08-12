package tp_backend_v1.solicitudesService.dtos;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonProperty; // <--- Importar

@Data
public class TarifaDto {

    @JsonProperty("id_tarifa")
    private Long id_tarifa;

    @JsonProperty("valor_km") // <--- Forza que el JSON diga "valor_km"
    private Double valor_km;  // Sugerencia: Usa Double (Wrapper), no double

    @JsonProperty("valor_lts_combustible") // <--- Forza el nombre exacto
    private Double valor_lts_combustible;
}