package cl.duoc.redpatrimonial.repository;

import cl.duoc.redpatrimonial.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RecintoRepository extends JpaRepository<Recinto, Long> {
    List<Recinto> findByActivoTrueOrderByNombreAsc();

    org.springframework.data.domain.Page<Recinto> findByActivoTrue(org.springframework.data.domain.Pageable pageable);

    @Query("""
        SELECT r FROM Recinto r
        WHERE r.activo = true
          AND (:q IS NULL OR LOWER(r.nombre) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(r.comuna) LIKE LOWER(CONCAT('%', :q, '%')))
          AND (:tipo IS NULL OR r.tipo = :tipo)
          AND (:estado IS NULL OR r.estado = :estado)
        ORDER BY r.nombre
        """)
    List<Recinto> buscar(@Param("q") String q,
                         @Param("tipo") TipoRecinto tipo,
                         @Param("estado") EstadoRecinto estado);
}
