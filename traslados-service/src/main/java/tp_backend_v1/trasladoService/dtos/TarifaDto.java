package tp_backend_v1.trasladoService.dtos;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonProperty; // <--- Importar

@Data
public class TarifaDto {

    @JsonProperty("valor_km") // <--- Coincide con el emisor
    private Double valor_km;

    @JsonProperty("valor_lts_combustible") // <--- Coincide con el emisor
    private Double valor_lts_combustible;
}