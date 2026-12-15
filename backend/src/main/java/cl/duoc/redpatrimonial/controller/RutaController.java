package cl.duoc.redpatrimonial.controller;

import cl.duoc.redpatrimonial.dto.RutaDtos.*;
import cl.duoc.redpatrimonial.security.AppUserDetails;
import cl.duoc.redpatrimonial.service.RutaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rutas")
@RequiredArgsConstructor
public class RutaController {

    private final RutaService rutaService;

    /** CU-13: catálogo de rutas sugeridas (público). */
    @GetMapping("/oficiales")
    public List<RutaResponse> oficiales() {
        return rutaService.oficiales(false);
    }

    /** CU-34: incluye borradores (Admin). */
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public List<RutaResponse> todasOficiales() {
        return rutaService.oficiales(true);
    }

    /** CU-12: calcular sin guardar (público). */
    @PostMapping("/calcular")
    public RutaResponse calcular(@Valid @RequestBody CalculoRutaRequest req) {
        return rutaService.calcular(req);
    }

    /** CU-14: mis rutas guardadas. */
    @GetMapping("/mias")
    public List<RutaResponse> mias(@AuthenticationPrincipal AppUserDetails user) {
        return rutaService.misRutas(user.getId());
    }

    @GetMapping("/{id}")
    public RutaResponse obtener(@PathVariable Long id) {
        return rutaService.obtener(id);
    }

    /** Guarda una ruta: personal (Turista/Docente) u oficial (Admin). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RutaResponse crear(@AuthenticationPrincipal AppUserDetails user, @Valid @RequestBody RutaRequest req) {
        return rutaService.crear(user, req);
    }

    @PutMapping("/{id}")
    public RutaResponse actualizar(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id,
                                   @Valid @RequestBody RutaRequest req) {
        return rutaService.actualizar(user, id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id) {
        rutaService.eliminar(user, id);
    }
}
