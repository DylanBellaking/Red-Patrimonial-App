package cl.duoc.redpatrimonial.model;

import jakarta.persistence.*;
import lombok.*;

/** Guía voluntario (datos simulados) registrado por el Encargado (CU-28). */
@Entity
@Table(name = "guias")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Guia {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    /** Ej: "Español, Inglés". */
    private String idiomas;

    /** Disponibilidad en texto, ej: "Lun a Vie 10:00 - 13:00". */
    private String disponibilidad;

    @Builder.Default
    private boolean activo = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recinto_id")
    private Recinto recinto;

    /** Cuenta de usuario del guía (opcional), para CU-30 y CU-31. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;
}
