package cl.duoc.redpatrimonial.dto;

import cl.duoc.redpatrimonial.model.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public final class RecintoDtos {
    private RecintoDtos() {}

    public record RecintoRequest(
            @NotBlank @Size(max = 120) String nombre,
            @NotNull TipoRecinto tipo,
            @NotBlank String direccion,
            String comuna,
            @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") Double latitud,
            @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") Double longitud,
            @Size(max = 4000) String descripcionHistorica,
            String horarioRegular,
            List<String> imagenes) {}

    public record EstadoRequest(@NotNull EstadoRecinto estado) {}

    public record RecintoResponse(Long id, String nombre, TipoRecinto tipo, String direccion,
                                  String comuna, Double latitud, Double longitud,
                                  String descripcionHistorica, String horarioRegular,
                                  EstadoRecinto estado, List<String> imagenes, boolean activo,
                                  LocalDateTime actualizadoEn, Double distanciaKm) {
        public static RecintoResponse from(Recinto r) {
            return from(r, null);
        }

        public static RecintoResponse from(Recinto r, Double distanciaKm) {
            return new RecintoResponse(r.getId(), r.getNombre(), r.getTipo(), r.getDireccion(),
                    r.getComuna(), r.getLatitud(), r.getLongitud(), r.getDescripcionHistorica(),
                    r.getHorarioRegular(), r.getEstado(), List.copyOf(r.getImagenes()),
                    r.isActivo(), r.getActualizadoEn(), distanciaKm);
        }
    }

    public record BloqueRequest(
            @NotNull @FutureOrPresent LocalDate fecha,
            @NotNull LocalTime horaInicio,
            @NotNull LocalTime horaFin,
            @Size(max = 255) String observacion) {}

    public record BloqueResponse(Long id, Long recintoId, LocalDate fecha, LocalTime horaInicio,
                                 LocalTime horaFin, String observacion) {
        public static BloqueResponse from(BloqueHorario b) {
            return new BloqueResponse(b.getId(), b.getRecinto().getId(), b.getFecha(),
                    b.getHoraInicio(), b.getHoraFin(), b.getObservacion());
        }
    }
}
