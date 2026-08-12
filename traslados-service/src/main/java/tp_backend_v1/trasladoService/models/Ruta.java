package tp_backend_v1.trasladoService.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity(name = "Ruta")
@Table(name = "RUTAS")
@Getter
@Setter
public class Ruta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_RUTA")
    private Long id_ruta;

    @Column(name = "ID_SOLICITUD", nullable = false)
    private Long id_solicitud;

    @Column(name = "CANTIDAD_DEPOSITOS", nullable = false)
    private int cantidad_depositos;

    @Column(name = "CANTIDAD_TRAMOS", nullable = false)
    private int cantidad_tramos;

    @Column(name = "LATITUD_ORIGEN", nullable = false)
    private Double latitud_origen;

    @Column(name = "LONGITUD_ORIGEN", nullable = false)
    private Double longitud_origen;

    @Column(name = "LATITUD_DESTINO", nullable = false)
    private Double latitud_destino;

    @Column(name = "LONGITUD_DESTINO", nullable = false)
    private Double longitud_destino;

    @Column(name = "DEFINITIVA", nullable = false)
    private Boolean es_definitiva;

    @Column(name = "TIEMPO_ESTIMADO")
    private Double tiempo_estimado;

    @Column(name = "TIEMPO_REAL")
    private Double tiempo_real;

    @Column(name = "COSTO_ESTIMADO")
    private Double costo_estimado;

    @Column(name = "COSTO_REAL")
    private Double costo_real;

    @OneToMany(mappedBy = "ruta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("numero_tramo ASC")
    private List<Tramo> tramos = new ArrayList<>();

    public int getCantidadDepositos(){return cantidad_depositos;}

    public int getCantidadTramos(){return cantidad_tramos;}

    public void setDefinitiva(boolean b) {
        this.es_definitiva = b;
    }
}
