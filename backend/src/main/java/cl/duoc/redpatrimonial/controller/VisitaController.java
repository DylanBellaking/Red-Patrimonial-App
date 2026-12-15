package cl.duoc.redpatrimonial.controller;

import cl.duoc.redpatrimonial.dto.VisitaDtos.*;
import cl.duoc.redpatrimonial.security.AppUserDetails;
import cl.duoc.redpatrimonial.service.VisitaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class VisitaController {

    private final VisitaService service;

    // ---------- Docente: salidas pedagógicas ----------
    @PostMapping("/salidas")
    @PreAuthorize("hasRole('DOCENTE')")
    @ResponseStatus(HttpStatus.CREATED)
    public SalidaResponse crearSalida(@AuthenticationPrincipal AppUserDetails user,
                                      @Valid @RequestBody SalidaRequest req) {
        return service.crearSalida(user, req);
    }

    @GetMapping("/salidas")
    @PreAuthorize("hasRole('DOCENTE')")
    public List<SalidaResponse> misSalidas(@AuthenticationPrincipal AppUserDetails user) {
        return service.misSalidas(user);
    }

    @GetMapping("/salidas/{id}")
    @PreAuthorize("hasRole('DOCENTE')")
    public SalidaResponse salida(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id) {
        return service.salida(user, id);
    }

    // ---------- Docente: visitas ----------
    @PostMapping("/visitas")
    @PreAuthorize("hasRole('DOCENTE')")
    @ResponseStatus(HttpStatus.CREATED)
    public VisitaResponse solicitar(@AuthenticationPrincipal AppUserDetails user,
                                    @Valid @RequestBody VisitaRequest req) {
        return service.solicitar(user, req);
    }

    @GetMapping("/visitas/mias")
    @PreAuthorize("hasRole('DOCENTE')")
    public List<VisitaResponse> misVisitas(@AuthenticationPrincipal AppUserDetails user) {
        return service.misVisitas(user);
    }

    @PutMapping("/visitas/{id}")
    @PreAuthorize("hasRole('DOCENTE')")
    public VisitaResponse modificar(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id,
                                    @Valid @RequestBody VisitaRequest req) {
        return service.modificar(user, id, req);
    }

    @PatchMapping("/visitas/{id}/cancelar")
    @PreAuthorize("hasRole('DOCENTE')")
    public VisitaResponse cancelar(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id) {
        return service.cancelar(user, id);
    }

    // ---------- Encargado ----------
    @GetMapping("/visitas/recinto")
    @PreAuthorize("hasAnyRole('ENCARGADO','ADMIN')")
    public List<VisitaResponse> solicitudes(@AuthenticationPrincipal AppUserDetails user,
                                            @RequestParam(required = false) Long recintoId) {
        return service.solicitudesDeRecinto(user, recintoId);
    }

    @PatchMapping("/visitas/{id}/respuesta")
    @PreAuthorize("hasAnyRole('ENCARGADO','ADMIN')")
    public VisitaResponse responder(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id,
                                    @RequestBody RespuestaVisitaRequest req) {
        return service.responder(user, id, req);
    }

    @PatchMapping("/visitas/{id}/guia")
    @PreAuthorize("hasAnyRole('ENCARGADO','ADMIN')")
    public VisitaResponse asignarGuia(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id,
                                      @Valid @RequestBody AsignarGuiaRequest req) {
        return service.asignarGuia(user, id, req.guiaId());
    }

    // ---------- Guía ----------
    @GetMapping("/guia/recorridos")
    @PreAuthorize("hasRole('GUIA')")
    public List<VisitaResponse> recorridos(@AuthenticationPrincipal AppUserDetails user) {
        return service.recorridosDelGuia(user);
    }

    @PatchMapping("/guia/recorridos/{id}")
    @PreAuthorize("hasRole('GUIA')")
    public VisitaResponse confirmar(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id,
                                    @RequestBody ConfirmacionRequest req) {
        return service.confirmarAsignacion(user, id, req.confirmar());
    }
}
