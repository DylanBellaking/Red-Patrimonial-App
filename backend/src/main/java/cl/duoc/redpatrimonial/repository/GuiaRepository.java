package cl.duoc.redpatrimonial.repository;

import cl.duoc.redpatrimonial.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface GuiaRepository extends JpaRepository<Guia, Long> {
    List<Guia> findByRecintoIdOrderByNombreAsc(Long recintoId);
    List<Guia> findByRecintoIdAndActivoTrue(Long recintoId);
    Optional<Guia> findByUsuarioId(Long usuarioId);
}
