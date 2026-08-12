package tp_backend_v1.trasladoService.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class SolicitudDto {
    private Long id_solicitud;
    private Long fk_cliente;
    private Long fk_tarifa;

    @JsonProperty("fk_contenedor")
    private Long fk_contenedor;

    private Double costo_estimado;
    private Double costo_final;
    private Double tiempo_estimado;
    private Double tiempo_real;
    
    // Campos actualizados para usar coordenadas
    private String latitudOrigen;
    private String longitudOrigen;
    private String latitudDestino;
    private String longitudDestino;

    public Long getFkContenedor() {
        return this.fk_contenedor;
    }
}
