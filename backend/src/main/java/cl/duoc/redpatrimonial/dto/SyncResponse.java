package cl.duoc.redpatrimonial.dto;

import java.time.LocalDateTime;
import java.util.List;

/** Paquete de sincronización para la app (CU-04). */
public record SyncResponse(
        List<RecintoDtos.RecintoResponse> recintos,
        List<PublicacionDtos.EventoResponse> eventos,
        List<PublicacionDtos.AvisoResponse> avisos,
        List<RutaDtos.RutaResponse> rutas,
        LocalDateTime servidorEn) {}
