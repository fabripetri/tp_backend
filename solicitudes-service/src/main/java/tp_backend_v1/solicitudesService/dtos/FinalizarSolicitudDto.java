package tp_backend_v1.solicitudesService.dtos;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
public class FinalizarSolicitudDto {

    // Coincide con: body.put("costo_final", costoTotalRuta);
    @JsonProperty("costo_final")
    private Double costoFinal;

    // Coincide con: body.put("tiempo_real", horasTotales);
    @JsonProperty("tiempo_real")
    private Double tiempoReal;
}