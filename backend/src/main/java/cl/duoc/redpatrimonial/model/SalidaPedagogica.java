package cl.duoc.redpatrimonial.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Plan de salida pedagógica del Docente (CU-16). */
@Entity
@Table(name = "salidas_pedagogicas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SalidaPedagogica {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "docente_id")
    private Usuario docente;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private Integer tamanoGrupo;

    @Column(length = 500)
    private String objetivo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ruta_id")
    private Ruta ruta;

    @Builder.Default
    private LocalDateTime creadoEn = LocalDateTime.now();
}
