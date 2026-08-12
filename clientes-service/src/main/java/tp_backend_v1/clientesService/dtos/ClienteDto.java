package tp_backend_v1.clientesService.dtos;

import lombok.Data;

@Data

public class ClienteDto {
    private Long id_cliente;
    private String nombre;
    private String apellido;
    private String telefono;
    private String email;
}
