package tp_backend_v1.solicitudesService.dtos;

import lombok.Data;

@Data
public class CrearHistorialDto {
    private Long id_estado;
    private String observaciones;

    // Getters y Setters
    public Long getId_estado() {
        return id_estado;
    }

    public void setId_estado(Long id_estado) {
        this.id_estado = id_estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
