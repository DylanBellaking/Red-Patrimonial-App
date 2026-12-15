package cl.duoc.redpatrimonial.dto;

import cl.duoc.redpatrimonial.model.Favorito;
import cl.duoc.redpatrimonial.model.Notificacion;
import cl.duoc.redpatrimonial.model.TipoFavorito;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/** DTOs de notificaciones (CU-15) y favoritos (CU-14). */
public final class NotificacionDtos {
    private NotificacionDtos() {}

    public record NotificacionResponse(Long id, String titulo, String mensaje, Long recintoId,
                                       boolean leida, LocalDateTime creadoEn) {
        public static NotificacionResponse from(Notificacion n) {
            return new NotificacionResponse(n.getId(), n.getTitulo(), n.getMensaje(), n.getRecintoId(),
                    n.isLeida(), n.getCreadoEn());
        }
    }

    public record FavoritoRequest(
            @NotNull TipoFavorito tipo,
            @NotNull Long refId,
            @NotBlank @Size(max = 160) String titulo,
            @Size(max = 160) String subtitulo) {}

    public record FavoritoResponse(Long id, TipoFavorito tipo, Long refId, String titulo,
                                   String subtitulo, LocalDateTime creadoEn) {
        public static FavoritoResponse from(Favorito f) {
            return new FavoritoResponse(f.getId(), f.getTipo(), f.getRefId(), f.getTitulo(),
                    f.getSubtitulo(), f.getCreadoEn());
        }
    }
}
