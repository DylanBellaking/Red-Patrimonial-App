package cl.duoc.redpatrimonial.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record ApiError(int status, String error, String mensaje,
                       Map<String, String> campos, LocalDateTime fecha) {}
