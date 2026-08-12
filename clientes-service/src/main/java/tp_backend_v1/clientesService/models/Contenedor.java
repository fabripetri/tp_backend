package tp_backend_v1.clientesService.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity(name= "CONTENEDOR" )
@Table(name = "CONTENEDORES") // Es buena práctica definir el nombre de la tabla
@Getter
@Setter
@NoArgsConstructor
public class Contenedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CONTENEDOR")
    private Long id_contenedor;

    @Column(name = "PESO_KG", nullable = false) //
    private Double peso_kg;

    @Column(name = "VOLUMEN_M3", nullable = false) //
    private Double volumen_m3;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_CLIENTE", nullable = true)
    private Cliente cliente;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_ESTADO_CONTENEDOR", nullable = false)
    private EstadoContenedor estado;

}
