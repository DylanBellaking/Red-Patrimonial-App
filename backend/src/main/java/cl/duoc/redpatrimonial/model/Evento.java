package cl.duoc.redpatrimonial.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Evento cultural o litúrgico georreferenciado por su recinto (CU-11, CU-24). */
@Entity
@Table(name = "eventos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Evento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recinto_id")
    private Recinto recinto;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoEvento tipo;

    @Column(nullable = false)
    private LocalDateTime fechaHora;

    @Column(length = 2000)
    private String descripcion;

    private String imagenUrl;

    /** Moderación del Administrador (CU-35). */
    @Builder.Default
    private boolean oculto = false;

    @Builder.Default
    private LocalDateTime creadoEn = LocalDateTime.now();
}
