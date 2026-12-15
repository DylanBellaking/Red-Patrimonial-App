package cl.duoc.redpatrimonial.dto;

import cl.duoc.redpatrimonial.model.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** DTOs de salidas pedagógicas, visitas y guías (CU-16 a CU-20, CU-27 a CU-31). */
public final class VisitaDtos {
    private VisitaDtos() {}

    public record SalidaRequest(
            @NotBlank @Size(max = 120) String nombre,
            @NotNull @FutureOrPresent LocalDate fecha,
            @NotNull @Min(1) @Max(200) Integer tamanoGrupo,
            @Size(max = 500) String objetivo,
            Long rutaId) {}

    public record SalidaResponse(Long id, String nombre, LocalDate fecha, Integer tamanoGrupo,
                                 String objetivo, Long rutaId, String rutaNombre,
                                 Integer duracionTotalMin, List<String> advertencias,
                                 List<VisitaResponse> visitas) {}

    public record VisitaRequest(
            @NotNull Long recintoId,
            @NotNull @Future LocalDateTime fechaHora,
            @NotNull @Min(1) @Max(200) Integer tamanoGrupo,
            @Size(max = 500) String comentario,
            boolean requiereGuia,
            Long salidaId) {}

    public record VisitaResponse(Long id, Long recintoId, String recintoNombre,
                                 Long docenteId, String docenteNombre, String institucion,
                                 LocalDateTime fechaHora, Integer tamanoGrupo, String comentario,
                                 boolean requiereGuia, EstadoVisita estado, String motivoRechazo,
                                 Long guiaId, String guiaNombre, EstadoAsignacion estadoAsignacion,
                                 Long salidaId, Double latitud, Double longitud) {
        public static VisitaResponse from(Visita v) {
            Recinto r = v.getRecinto();
            Usuario d = v.getDocente();
            Guia g = v.getGuia();
            return new VisitaResponse(v.getId(), r.getId(), r.getNombre(), d.getId(),
                    d.getNombre(), d.getInstitucion(), v.getFechaHora(), v.getTamanoGrupo(),
                    v.getComentario(), v.isRequiereGuia(), v.getEstado(), v.getMotivoRechazo(),
                    g != null ? g.getId() : null, g != null ? g.getNombre() : null,
                    v.getEstadoAsignacion(),
                    v.getSalida() != null ? v.getSalida().getId() : null,
                    r.getLatitud(), r.getLongitud());
        }
    }

    /** Encargado acepta/rechaza o propone otro horario (CU-27). */
    public record RespuestaVisitaRequest(boolean aceptar, String motivo,
                                         LocalDateTime nuevaFechaHora) {}

    public record AsignarGuiaRequest(@NotNull Long guiaId) {}

    public record ConfirmacionRequest(boolean confirmar) {}

    public record GuiaRequest(
            @NotBlank @Size(max = 80) String nombre,
            String idiomas,
            String disponibilidad,
            Boolean activo,
            Long usuarioId) {}

    public record GuiaResponse(Long id, String nombre, String idiomas, String disponibilidad,
                               boolean activo, Long recintoId, Long usuarioId) {
        public static GuiaResponse from(Guia g) {
            return new GuiaResponse(g.getId(), g.getNombre(), g.getIdiomas(),
                    g.getDisponibilidad(), g.isActivo(), g.getRecinto().getId(),
                    g.getUsuario() != null ? g.getUsuario().getId() : null);
        }
    }
}
