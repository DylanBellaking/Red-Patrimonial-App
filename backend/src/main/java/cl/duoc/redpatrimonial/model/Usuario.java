package cl.duoc.redpatrimonial.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    /** Hash BCrypt, nunca la contraseña en texto plano. */
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    /** Colegio o institución (perfil Docente). */
    private String institucion;

    /** Recinto que administra (Encargado) o al que pertenece (Guía). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recinto_id")
    private Recinto recinto;

    @Builder.Default
    private boolean activo = true;

    /** Preferencia del perfil (CU-03): recibir notificaciones (CU-15). */
    @Builder.Default
    private boolean notificaciones = true;

    @Builder.Default
    private LocalDateTime creadoEn = LocalDateTime.now();
}
