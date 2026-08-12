package tp_backend_v1.trasladoService.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity(name = "EstadoTramo")
@Table(name = "ESTADOS_TRAMOS")
@Getter
@Setter
@NoArgsConstructor


public class EstadoTramo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ESTADO_TRAMO")
    private Long id_estado_tramo;

    @Column(name = "NOMBRE", nullable = false)
    private String nombre;

    @Column(name = "DESCRIPCION", nullable = false)
    private String descripcion;


}
