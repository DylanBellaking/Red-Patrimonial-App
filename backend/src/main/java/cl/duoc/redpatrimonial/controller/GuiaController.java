package cl.duoc.redpatrimonial.controller;

import cl.duoc.redpatrimonial.dto.VisitaDtos.GuiaRequest;
import cl.duoc.redpatrimonial.dto.VisitaDtos.GuiaResponse;
import cl.duoc.redpatrimonial.security.AppUserDetails;
import cl.duoc.redpatrimonial.service.GuiaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/recintos/{recintoId}/guias")
@RequiredArgsConstructor
public class GuiaController {

    private final GuiaService guiaService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ENCARGADO','ADMIN')")
    public List<GuiaResponse> listar(@PathVariable Long recintoId) {
        return guiaService.listar(recintoId);
    }

    /** CU-18: el docente ve disponibilidad de guías para una fecha. */
    @GetMapping("/disponibles")
    @PreAuthorize("isAuthenticated()")
    public List<GuiaResponse> disponibles(@PathVariable Long recintoId,
                                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                                          LocalDateTime fechaHora) {
        return guiaService.disponibles(recintoId, fechaHora);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ENCARGADO','ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public GuiaResponse crear(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long recintoId,
                              @Valid @RequestBody GuiaRequest req) {
        return guiaService.crear(user, recintoId, req);
    }

    @PutMapping("/{guiaId}")
    @PreAuthorize("hasAnyRole('ENCARGADO','ADMIN')")
    public GuiaResponse actualizar(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long recintoId,
                                   @PathVariable Long guiaId, @Valid @RequestBody GuiaRequest req) {
        return guiaService.actualizar(user, guiaId, req);
    }

    @DeleteMapping("/{guiaId}")
    @PreAuthorize("hasAnyRole('ENCARGADO','ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long recintoId,
                         @PathVariable Long guiaId) {
        guiaService.eliminar(user, guiaId);
    }
}
