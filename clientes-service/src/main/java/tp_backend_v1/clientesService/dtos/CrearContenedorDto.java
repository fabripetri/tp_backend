package tp_backend_v1.clientesService.dtos;
import lombok.Data;

@Data
public class CrearContenedorDto {
    private Long id_cliente;
    private Long id_estado;
    private Double peso_kg;
    private Double volumen_m3;
}
