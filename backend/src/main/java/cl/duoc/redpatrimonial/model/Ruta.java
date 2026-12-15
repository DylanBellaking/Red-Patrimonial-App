package cl.duoc.redpatrimonial.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Ruta patrimonial: oficial (Admin, CU-34) o personal (usuario, CU-12). */
@Entity
@Table(name = "rutas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Ruta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 1000)
    private String descripcion;

    @Builder.Default
    private boolean oficial = false;

    @Builder.Default
    private boolean publicada = true;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private MedioTraslado medio = MedioTraslado.A_PIE;

    private Integer duracionEstimadaMin;

    private Double distanciaKm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creador_id")
    private Usuario creador;

    @OneToMany(mappedBy = "ruta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden ASC")
    @Builder.Default
    private List<ParadaRuta> paradas = new ArrayList<>();

    @Builder.Default
    private LocalDateTime creadoEn = LocalDateTime.now();

    public void agregarParada(Recinto recinto) {
        ParadaRuta p = new ParadaRuta();
        p.setRuta(this);
        p.setRecinto(recinto);
        p.setOrden(paradas.size() + 1);
        paradas.add(p);
    }
}
