package cl.duoc.redpatrimonial.repository;

import cl.duoc.redpatrimonial.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AvisoRepository extends JpaRepository<Aviso, Long> {
    List<Aviso> findByOcultoFalseAndVigenteHastaAfterOrderByCreadoEnDesc(LocalDateTime ahora);
    List<Aviso> findByRecintoIdOrderByCreadoEnDesc(Long recintoId);
    List<Aviso> findAllByOrderByCreadoEnDesc();
}
