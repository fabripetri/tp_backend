package tp_backend_v1.solicitudesService.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity(name = "Tarifa")
@Table(name = "TARIFAS")
@Getter
@Setter
@NoArgsConstructor


public class Tarifa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_TARIFA")
    private Long id_tarifa;

    @Column(name = "VALOR_KM", nullable = false)
    private double valor_km;

    @Column(name = "VALOR_LTS_COMBUSTIBLE", nullable = false)
    private double valor_lts_combustible;



}
