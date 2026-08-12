package tp_backend_v1.trasladoService.dtos;

import lombok.Data;

@Data
public class DepositoDto {
    private String nombre;
    private String direccion_textual;
    private Double latitud;
    private Double longitud;
    private Double costo_estadia_diario;
}
