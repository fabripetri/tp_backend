package tp_backend_v1.trasladoService.dtos;

import lombok.Data;

@Data
public class TramoDetalleDto {
    private RutaDto ruta;
    private CamionDto camion;
    private DepositoDto deposito_origen;
    private DepositoDto deposito_destino;
    private EstadoTramoDto estado_tramo;
    private Integer numero_tramo;
}
