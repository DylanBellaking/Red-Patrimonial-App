package cl.duoc.redpatrimonial.controller;

import cl.duoc.redpatrimonial.dto.NotificacionDtos.NotificacionResponse;
import cl.duoc.redpatrimonial.security.AppUserDetails;
import cl.duoc.redpatrimonial.service.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** CU-15 Notificaciones del usuario autenticado. */
@RestController
@RequestMapping("/api/notificaciones")
@RequiredArgsConstructor
public class NotificacionController {

    private final NotificacionService notificacionService;

    @GetMapping
    public List<NotificacionResponse> mias(@AuthenticationPrincipal AppUserDetails user) {
        return notificacionService.mias(user);
    }

    @PatchMapping("/{id}/leida")
    public NotificacionResponse marcarLeida(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id) {
        return notificacionService.marcarLeida(user, id);
    }

    @PatchMapping("/leidas")
    public Map<String, Integer> marcarTodas(@AuthenticationPrincipal AppUserDetails user) {
        return Map.of("marcadas", notificacionService.marcarTodasLeidas(user));
    }
}
