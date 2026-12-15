package cl.duoc.redpatrimonial.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Ficha patrimonial del recinto (CU-08, CU-21, CU-32). */
@Entity
@Table(name = "recintos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Recinto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoRecinto tipo;

    @Column(nullable = false)
    private String direccion;

    @Column(length = 60)
    private String comuna;

    @Column(nullable = false)
    private Double latitud;

    @Column(nullable = false)
    private Double longitud;

    @Column(length = 4000)
    private String descripcionHistorica;

    /** Horario regular en texto, ej: "Lun a Sáb 09:00 - 19:00". */
    private String horarioRegular;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EstadoRecinto estado = EstadoRecinto.CERRADO;

    /** Galería multimedia simulada (URLs de imágenes de prueba). */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "recinto_imagenes", joinColumns = @JoinColumn(name = "recinto_id"))
    @Column(name = "url")
    @Builder.Default
    private List<String> imagenes = new ArrayList<>();

    @Builder.Default
    private boolean activo = true;

    @Builder.Default
    private LocalDateTime actualizadoEn = LocalDateTime.now();
}
