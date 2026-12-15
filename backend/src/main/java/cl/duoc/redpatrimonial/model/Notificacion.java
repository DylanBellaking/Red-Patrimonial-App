package cl.duoc.redpatrimonial.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Notificación para un usuario (CU-15). El backend la guarda en la tabla "notificaciones"
 * y la app la descarga al sincronizar y la muestra como notificación del teléfono.
 */
@Entity
@Table(name = "notificaciones")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notificacion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false, length = 400)
    private String mensaje;

    /** Recinto relacionado (para abrir su ficha desde la app). */
    private Long recintoId;

    @Builder.Default
    private boolean leida = false;

    @Builder.Default
    private LocalDateTime creadoEn = LocalDateTime.now();
}
