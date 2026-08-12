package tp_backend_v1.clientesService.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity(name = "EstadoContenedor")
@Table(name = "ESTADOS_CONTENEDORES")
@Getter
@Setter
@NoArgsConstructor

public class EstadoContenedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ESTADO_CONTENEDOR")
    private Long id_estado_contenedor;

    @Column(name = "NOMBRE", nullable = false)
    private String estado;

    @Column(name = "DESCRIPCION")
    private String descripcion;


}
