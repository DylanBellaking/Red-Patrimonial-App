package cl.duoc.redpatrimonial.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "paradas_ruta")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ParadaRuta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ruta_id")
    private Ruta ruta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recinto_id")
    private Recinto recinto;

    @Column(nullable = false)
    private Integer orden;
}
