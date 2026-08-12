package tp_backend_v1.trasladoService.dtos;

import lombok.Data;

@Data
public class ContenedorDto {
    // Este DTO se usa tanto internamente como para mapear respuestas externas de clientes-service
    private Long id_contenedor;
    private Double peso_kg;
    private Double volumen_m3;
}
