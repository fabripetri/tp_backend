package tp_backend_v1.trasladoService.dtos;

import lombok.Data;

@Data
public class FinalizarTramoDto {
    // DTO mínimo para finalizar tramo
    private Double costoReal;
    private String fechaHoraFin; // ISO-8601
}
