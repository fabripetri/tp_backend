package tp_backend_v1.trasladoService.dtos;

import lombok.Data;

@Data
public class CrearTramoDto {
    private Long id_ruta;
    private Long id_camion;
    private Long id_deposito_origen;
    private Long id_deposito_destino;
    private Long id_estado_tramo;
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
}
