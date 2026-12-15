package cl.duoc.redpatrimonial.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Favorito de un usuario (CU-14). Se usa también para saber a quién notificar (CU-15). */
@Entity
@Table(name = "favoritos",
        uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "tipo", "ref_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Favorito {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoFavorito tipo;

    /** Id del recinto, evento o ruta. */
    @Column(name = "ref_id", nullable = false)
    private Long refId;

    @Column(nullable = false, length = 160)
    private String titulo;

    @Column(length = 160)
    private String subtitulo;

    @Builder.Default
    private LocalDateTime creadoEn = LocalDateTime.now();
}
