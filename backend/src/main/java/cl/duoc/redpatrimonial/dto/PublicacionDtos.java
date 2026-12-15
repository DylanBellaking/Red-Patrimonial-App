package cl.duoc.redpatrimonial.dto;

import cl.duoc.redpatrimonial.model.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

/** DTOs de eventos (CU-24) y avisos (CU-25). */
public final class PublicacionDtos {
    private PublicacionDtos() {}

    public record EventoRequest(
            Long recintoId, // solo lo usa el Admin; el Encargado publica en su recinto
            @NotBlank @Size(max = 120) String titulo,
            @NotNull TipoEvento tipo,
            @NotNull @Future LocalDateTime fechaHora,
            @Size(max = 2000) String descripcion,
            String imagenUrl) {}

    public record EventoResponse(Long id, Long recintoId, String recintoNombre, Double latitud,
                                 Double longitud, String titulo, TipoEvento tipo,
                                 LocalDateTime fechaHora, String descripcion, String imagenUrl,
                                 boolean oculto) {
        public static EventoResponse from(Evento e) {
            Recinto r = e.getRecinto();
            return new EventoResponse(e.getId(), r.getId(), r.getNombre(), r.getLatitud(),
                    r.getLongitud(), e.getTitulo(), e.getTipo(), e.getFechaHora(),
                    e.getDescripcion(), e.getImagenUrl(), e.isOculto());
        }
    }

    public record AvisoRequest(
            @NotNull TipoAviso tipo,
            @NotBlank @Size(max = 280) String mensaje,
            @NotNull @Future LocalDateTime vigenteHasta) {}

    public record AvisoResponse(Long id, Long recintoId, String recintoNombre, Double latitud,
                                Double longitud, TipoAviso tipo, String mensaje,
                                LocalDateTime vigenteHasta, boolean oculto,
                                LocalDateTime creadoEn) {
        public static AvisoResponse from(Aviso a) {
            Recinto r = a.getRecinto();
            return new AvisoResponse(a.getId(), r.getId(), r.getNombre(), r.getLatitud(),
                    r.getLongitud(), a.getTipo(), a.getMensaje(), a.getVigenteHasta(),
                    a.isOculto(), a.getCreadoEn());
        }
    }

    /** Admin: ocultar o mostrar una publicación (CU-35). */
    public record ModeracionRequest(boolean oculto) {}
}
