package cl.duoc.redpatrimonial.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Aviso o alerta levantada sobre el mapa, modelo tipo SoSafe (CU-25). */
@Entity
@Table(name = "avisos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Aviso {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recinto_id")
    private Recinto recinto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoAviso tipo;

    @Column(nullable = false, length = 280)
    private String mensaje;

    @Column(nullable = false)
    private LocalDateTime vigenteHasta;

    @Builder.Default
    private boolean oculto = false;

    @Builder.Default
    private LocalDateTime creadoEn = LocalDateTime.now();

    public boolean estaVigente() {
        return !oculto && vigenteHasta.isAfter(LocalDateTime.now());
    }
}
