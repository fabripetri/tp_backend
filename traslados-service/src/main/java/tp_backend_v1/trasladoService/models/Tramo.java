
package tp_backend_v1.trasladoService.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity(name = "Tramo")
@Table(name = "TRAMOS")
@Getter
@Setter
@NoArgsConstructor
public class Tramo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_TRAMO")
    private Long id_tramo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_RUTA", nullable = false)
    private Ruta ruta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_CAMION") // Se hace opcional
    private Camion camion;

    @ManyToOne
    @JoinColumn(name = "ID_DEPOSITO_ORIGEN")
    private Deposito deposito_origen;

    @ManyToOne
    @JoinColumn(name = "ID_DEPOSITO_DESTINO")
    private Deposito deposito_destino;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_ESTADO_TRAMO", nullable = false)
    private EstadoTramo estado_tramo;

    @Column(name = "NUMERO_TRAMO", nullable = false)
    private Integer numero_tramo;

    @Column(name = "LATITUD_ORIGEN", nullable = false)
    private Double latitud_origen;

    @Column(name = "LONGITUD_ORIGEN", nullable = false)
    private Double longitud_origen;

    @Column(name = "LATITUD_DESTINO", nullable = false)
    private Double latitud_destino;

    @Column(name = "LONGITUD_DESTINO", nullable = false)
    private Double longitud_destino;

    @Column(name = "TIPO", nullable = false)
    private String tipo;

    @Column(name = "COSTO_APROXIMADO") // Se hace opcional
    private Double costo_aproximado;

    @Column(name = "COSTO_REAL")
    private Double costo_real;

    @Column(name = "FECHA_HORA_INICIO") // Se hace opcional
    private LocalDateTime fecha_hora_inicio;

    @Column(name = "FECHA_HORA_FIN")
    private LocalDateTime fecha_hora_fin;


    public Double calcularCostoAproximado(Double valor_kms){
        costo_aproximado = this.longitud_destino * valor_kms;
        return  costo_aproximado;
    }

}
