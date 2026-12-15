package cl.duoc.redpatrimonial.dto;

import cl.duoc.redpatrimonial.model.Rol;
import cl.duoc.redpatrimonial.model.Usuario;
import jakarta.validation.constraints.*;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank @Size(max = 80) String nombre,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6, max = 60) String password,
            @NotNull Rol rol,
            String institucion) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password) {}

    public record AuthResponse(String token, UsuarioResponse usuario) {}

    public record PerfilUpdateRequest(
            @NotBlank @Size(max = 80) String nombre,
            String institucion,
            Boolean notificaciones) {}

    /** Admin: asignar rol y recinto a un usuario (CU-33). */
    public record AsignarRolRequest(@NotNull Rol rol, Long recintoId) {}

    public record UsuarioResponse(Long id, String nombre, String email, Rol rol,
                                  String institucion, Long recintoId, String recintoNombre,
                                  boolean activo, boolean notificaciones) {
        public static UsuarioResponse from(Usuario u) {
            return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getRol(),
                    u.getInstitucion(),
                    u.getRecinto() != null ? u.getRecinto().getId() : null,
                    u.getRecinto() != null ? u.getRecinto().getNombre() : null,
                    u.isActivo(), u.isNotificaciones());
        }
    }
}
