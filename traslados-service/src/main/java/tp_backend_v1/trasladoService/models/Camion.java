package tp_backend_v1.trasladoService.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity(name = "Camion")
@Table(name = "CAMIONES")
@Getter
@Setter
@NoArgsConstructor


public class Camion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CAMION")
    private Long id_camion;

    @Column(name = "PATENTE", nullable = false)
    private String patente;

    @Column(name = "NOMBRE_TRANSPORTISTA", nullable = false)
    private String nombre_transportista;

    @Column(name = "TELEFONO_TRANSPORTISTA", nullable = false)
    private String telefono_transportista;

    @Column(name = "CAPACIDAD_KG", nullable = false)
    private Double capacidad_kg;

    @Column(name = "COSTO_BASE_KM", nullable = false)
    private Double costo_base_km;

    @Column(name = "DISPONIBILIDAD", nullable = false)
    private boolean disponibilidad;

    @Column(name = "CAPACIDAD_VOLUMEN_M3", nullable = false)
    private double capacidad_volumen_m3;

    @Column(name = "CONSUMO_COMBUSTIBLE_KM", nullable = false)
    private double consumo_combustible_km;

}
