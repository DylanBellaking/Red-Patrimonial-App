package cl.duoc.redpatrimonial.controller;

import cl.duoc.redpatrimonial.dto.PublicacionDtos.*;
import cl.duoc.redpatrimonial.model.TipoEvento;
import cl.duoc.redpatrimonial.security.AppUserDetails;
import cl.duoc.redpatrimonial.service.PublicacionService;
import cl.duoc.redpatrimonial.service.PublicacionService.MisPublicaciones;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Eventos y avisos. GET públicos; escritura Encargado/Admin. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PublicacionController {

    private final PublicacionService service;

    // ---------- eventos ----------
    @GetMapping("/eventos")
    public List<EventoResponse> eventos(@RequestParam(required = false) Long recintoId,
                                        @RequestParam(required = false) TipoEvento tipo) {
        return service.eventosProximos(recintoId, tipo);
    }

    @GetMapping("/eventos/{id}")
    public EventoResponse evento(@PathVariable Long id) {
        return service.evento(id);
    }

    @PostMapping("/eventos")
    @PreAuthorize("hasAnyRole('ENCARGADO','ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public EventoResponse crearEvento(@AuthenticationPrincipal AppUserDetails user,
                                      @Valid @RequestBody EventoRequest req) {
        return service.crearEvento(user, req);
    }

    @PutMapping("/eventos/{id}")
    @PreAuthorize("hasAnyRole('ENCARGADO','ADMIN')")
    public EventoResponse actualizarEvento(@AuthenticationPrincipal AppUserDetails user,
                                           @PathVariable Long id, @Valid @RequestBody EventoRequest req) {
        return service.actualizarEvento(user, id, req);
    }

    @DeleteMapping("/eventos/{id}")
    @PreAuthorize("hasAnyRole('ENCARGADO','ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarEvento(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id) {
        service.eliminarEvento(user, id);
    }

    @PatchMapping("/eventos/{id}/moderacion")
    @PreAuthorize("hasRole('ADMIN')")
    public EventoResponse moderarEvento(@PathVariable Long id, @RequestBody ModeracionRequest req) {
        return service.moderarEvento(id, req.oculto());
    }

    // ---------- avisos ----------
    @GetMapping("/avisos")
    public List<AvisoResponse> avisos() {
        return service.avisosVigentes();
    }

    @PostMapping("/avisos")
    @PreAuthorize("hasRole('ENCARGADO')")
    @ResponseStatus(HttpStatus.CREATED)
    public AvisoResponse crearAviso(@AuthenticationPrincipal AppUserDetails user,
                                    @Valid @RequestBody AvisoRequest req) {
        return service.crearAviso(user, req);
    }

    @DeleteMapping("/avisos/{id}")
    @PreAuthorize("hasAnyRole('ENCARGADO','ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarAviso(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id) {
        service.eliminarAviso(user, id);
    }

    @PatchMapping("/avisos/{id}/moderacion")
    @PreAuthorize("hasRole('ADMIN')")
    public AvisoResponse moderarAviso(@PathVariable Long id, @RequestBody ModeracionRequest req) {
        return service.moderarAviso(id, req.oculto());
    }

    // ---------- listados de gestión ----------
    /** CU-26: mis publicaciones (Encargado). */
    @GetMapping("/encargado/publicaciones")
    @PreAuthorize("hasRole('ENCARGADO')")
    public MisPublicaciones misPublicaciones(@AuthenticationPrincipal AppUserDetails user) {
        return service.misPublicaciones(user);
    }

    /** CU-35: todas las publicaciones (Admin). */
    @GetMapping("/admin/publicaciones")
    @PreAuthorize("hasRole('ADMIN')")
    public MisPublicaciones todas() {
        return service.todasParaModeracion();
    }
}
