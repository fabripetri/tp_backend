package tp_backend_v1.trasladoService.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity(name = "Deposito")
@Table(name = "DEPOSITOS")
@Getter
@Setter
@NoArgsConstructor

public class Deposito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_DEPOSITO")
    private Long id_deposito;

    @Column(name = "NOMBRE", nullable = false)
    private String nombre;

    @Column(name = "DIRECCION_TEXTUAL")
    private String direccion_textual;

    @Column(name = "LATITUD", nullable = false)
    private Double latitud;

    @Column(name = "LONGITUD", nullable = false)
    private Double longitud;

    @Column(name = "COSTO_ESTADIA_DIARIO", nullable = false)
    private Double costo_estadia_diario;

}


