package tp_backend_v1.trasladoService.dtos;

import lombok.Data;

@Data
public class SolicitudYTarifaDto {

    // Formato 1: Campos planos (compatibilidad hacia atrás)
    private Long id_solicitud;
    private Long fk_cliente;
    private Long fk_contenedor;

    private String latitudOrigen;
    private String longitudOrigen;
    private String latitudDestino;
    private String longitudDestino;

    private double valor_km;
    private double valor_lts_combustible;

    // Formato 2: Objetos anidados (lo que envía solicitudes-service)
    private SolicitudDto solicitudDto;
    private TarifaDto tarifaDto;

    // Métodos de conveniencia: priorizan el formato anidado si viene, sino construyen desde los campos planos
    public SolicitudDto getSolicitud() {
        if (solicitudDto != null) {
            return solicitudDto;
        }
        SolicitudDto s = new SolicitudDto();
        s.setId_solicitud(id_solicitud);
        s.setFk_cliente(fk_cliente);
        s.setFk_contenedor(fk_contenedor);
        s.setLatitudOrigen(latitudOrigen);
        s.setLongitudOrigen(longitudOrigen);
        s.setLatitudDestino(latitudDestino);
        s.setLongitudDestino(longitudDestino);
        return s;
    }

    public TarifaDto getTarifa() {
        if (tarifaDto != null) {
            return tarifaDto;
        }
        TarifaDto t = new TarifaDto();
        t.setValor_km(valor_km);
        t.setValor_lts_combustible(valor_lts_combustible);
        return t;
    }
}
