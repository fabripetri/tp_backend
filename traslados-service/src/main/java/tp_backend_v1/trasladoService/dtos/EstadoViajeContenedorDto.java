package tp_backend_v1.trasladoService.dtos;

import lombok.Data;

@Data
public class EstadoViajeContenedorDto {
    private Long idContenedor;
    private Long idSolicitud;
    private Long idRuta;
    private String estado; // Ej: "En viaje", "En depósito", "Entregado"
    private String ubicacion; // Ej: "Tramo 2 de 5", "En Depósito Rosario"
}
