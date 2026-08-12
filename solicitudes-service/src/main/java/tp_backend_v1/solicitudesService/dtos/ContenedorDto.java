package tp_backend_v1.solicitudesService.dtos;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonProperty; // <--- 1. IMPORTANTE: Agregar este import

@Data
public class ContenedorDto {

    @JsonProperty("id_contenedor")
    private Long id_contenedor;

    @JsonProperty("id_cliente")
    private Long id_cliente;

    private Long id_estado;

    @JsonProperty("peso_kg")
    private Double peso_kg;

    @JsonProperty("volumen_m3")
    private Double volumen_m3;
}