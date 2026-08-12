package tp_backend_v1.trasladoService.dtos;

import lombok.Data;

@Data
public class CamionDto {
    private String patente;
    private String nombre_transportista;
    private String telefono_transportista;
    private double capacidad_kg;
    private double costo_base_km;
    private Boolean disponibilidad;
    private double capacidad_volumen_m3;
    private double consumo_combustible_km;

}

