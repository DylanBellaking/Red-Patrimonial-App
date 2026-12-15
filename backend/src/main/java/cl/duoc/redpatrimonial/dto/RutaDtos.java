package cl.duoc.redpatrimonial.dto;

import cl.duoc.redpatrimonial.model.*;
import jakarta.validation.constraints.*;

import java.util.List;

public final class RutaDtos {
    private RutaDtos() {}

    /** Crear ruta (personal u oficial). */
    public record RutaRequest(
            @NotBlank @Size(max = 120) String nombre,
            @Size(max = 1000) String descripcion,
            MedioTraslado medio,
            @NotEmpty List<Long> recintoIds,
            boolean optimizar,
            Boolean publicada) {}

    /** Solo calcular, sin guardar (CU-12). */
    public record CalculoRutaRequest(
            @NotEmpty List<Long> recintoIds,
            MedioTraslado medio,
            boolean optimizar,
            Double latInicio,
            Double lngInicio) {}

    public record ParadaResponse(int orden, Long recintoId, String recintoNombre,
                                 Double latitud, Double longitud, EstadoRecinto estado,
                                 int minutosDesdeAnterior) {}

    public record RutaResponse(Long id, String nombre, String descripcion, boolean oficial,
                               boolean publicada, MedioTraslado medio,
                               Integer duracionEstimadaMin, Double distanciaKm,
                               List<ParadaResponse> paradas, List<String> advertencias) {}
}
