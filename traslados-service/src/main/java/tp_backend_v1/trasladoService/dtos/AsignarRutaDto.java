package tp_backend_v1.trasladoService.dtos;

import lombok.Data;

@Data
public class AsignarRutaDto {

    private Long rutaId;

    public Long getRutaId(){return this.rutaId;}
}

