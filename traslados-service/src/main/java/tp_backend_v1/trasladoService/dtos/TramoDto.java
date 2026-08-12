package tp_backend_v1.trasladoService.dtos;

import lombok.Data;

@Data
public class TramoDto {
    private Long id_tramo;
    private Integer numero_tramo;
    private Double latitud_origen;
    private Double longitud_origen;
    private Double latitud_destino;
    private Double longitud_destino;
    private String tipo;
    private Double costo_aproximado;
    private Double costo_real;
    private String fecha_hora_inicio;
    private String fecha_hora_fin;

    private CamionDto camion;
    private String estado;
}
