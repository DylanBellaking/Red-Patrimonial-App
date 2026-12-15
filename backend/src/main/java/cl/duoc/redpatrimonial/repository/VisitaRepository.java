package cl.duoc.redpatrimonial.repository;

import cl.duoc.redpatrimonial.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VisitaRepository extends JpaRepository<Visita, Long> {
    List<Visita> findByDocenteIdOrderByFechaHoraDesc(Long docenteId);
    List<Visita> findByRecintoIdOrderByFechaHoraAsc(Long recintoId);
    List<Visita> findByGuiaIdOrderByFechaHoraAsc(Long guiaId);
    List<Visita> findBySalidaId(Long salidaId);

    /** Guías ocupados en una franja (para validar disponibilidad). */
    @Query("""
        SELECT v FROM Visita v
        WHERE v.guia.id = :guiaId
          AND v.estado <> cl.duoc.redpatrimonial.model.EstadoVisita.CANCELADA
          AND v.estadoAsignacion <> cl.duoc.redpatrimonial.model.EstadoAsignacion.RECHAZADA
          AND v.fechaHora BETWEEN :desde AND :hasta
        """)
    List<Visita> ocupacionGuia(@Param("guiaId") Long guiaId,
                               @Param("desde") LocalDateTime desde,
                               @Param("hasta") LocalDateTime hasta);
}
