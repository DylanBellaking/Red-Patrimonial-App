package cl.duoc.redpatrimonial.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Solicitud de visita grupal (CU-17 a CU-20, CU-27, CU-29 a CU-31). */
@Entity
@Table(name = "visitas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Visita {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "docente_id")
    private Usuario docente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recinto_id")
    private Recinto recinto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "salida_id")
    private SalidaPedagogica salida;

    @Column(nullable = false)
    private LocalDateTime fechaHora;

    @Column(nullable = false)
    private Integer tamanoGrupo;

    @Column(length = 500)
    private String comentario;

    @Builder.Default
    private boolean requiereGuia = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EstadoVisita estado = EstadoVisita.PENDIENTE;

    private String motivoRechazo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "guia_id")
    private Guia guia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private EstadoAsignacion estadoAsignacion = EstadoAsignacion.SIN_GUIA;

    @Builder.Default
    private LocalDateTime creadoEn = LocalDateTime.now();
}
