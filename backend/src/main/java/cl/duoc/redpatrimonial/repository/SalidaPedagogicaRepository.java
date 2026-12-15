package cl.duoc.redpatrimonial.repository;

import cl.duoc.redpatrimonial.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SalidaPedagogicaRepository extends JpaRepository<SalidaPedagogica, Long> {
    List<SalidaPedagogica> findByDocenteIdOrderByFechaDesc(Long docenteId);
}
