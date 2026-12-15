package cl.duoc.redpatrimonial.controller;

import cl.duoc.redpatrimonial.dto.RecintoDtos.*;
import cl.duoc.redpatrimonial.model.EstadoRecinto;
import cl.duoc.redpatrimonial.model.TipoRecinto;
import cl.duoc.redpatrimonial.security.AppUserDetails;
import cl.duoc.redpatrimonial.service.ImagenService;
import cl.duoc.redpatrimonial.service.RecintoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recintos")
@RequiredArgsConstructor
public class RecintoController {

    private final RecintoService recintoService;
    private final ImagenService imagenService;

    /** Listado paginado. Público. Ej: /api/recintos/pagina?page=0&size=5 */
    @GetMapping("/pagina")
    public Page<RecintoResponse> pagina(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size) {
        int tamano = Math.max(1, Math.min(size, 50));
        return recintoService.pagina(PageRequest.of(Math.max(page, 0), tamano, Sort.by("nombre")));
    }

    /** CU-09 / CU-21: subir una foto desde la galería del teléfono (multipart, campo "archivo"). */
    @PostMapping(value = "/{id}/imagenes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ENCARGADO','ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public RecintoResponse subirImagen(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id,
                                       @RequestPart("archivo") MultipartFile archivo) {
        RecintoService.verificarPermiso(user, id);
        return recintoService.agregarImagen(user, id, imagenService.guardar(archivo, "recintos"));
    }

    /** CU-05 / CU-07: listado con búsqueda y filtros. Público. */
    @GetMapping
    public List<RecintoResponse> listar(@RequestParam(required = false) String q,
                                        @RequestParam(required = false) TipoRecinto tipo,
                                        @RequestParam(required = false) EstadoRecinto estado) {
        return recintoService.buscar(q, tipo, estado);
    }

    /** CU-06: cercanos a una posición. Público. */
    @GetMapping("/cercanos")
    public List<RecintoResponse> cercanos(@RequestParam double lat, @RequestParam double lng,
                                          @RequestParam(defaultValue = "5") double radioKm) {
        return recintoService.cercanos(lat, lng, radioKm);
    }

    /** CU-08: ficha patrimonial. Público. */
    @GetMapping("/{id}")
    public RecintoResponse obtener(@PathVariable Long id) {
        return recintoService.obtener(id);
    }

    /** CU-10: bloques de apertura especial. Público. */
    @GetMapping("/{id}/bloques")
    public List<BloqueResponse> bloques(@PathVariable Long id) {
        return recintoService.bloques(id);
    }

    /** CU-32: alta de recinto. */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public RecintoResponse crear(@Valid @RequestBody RecintoRequest req) {
        return recintoService.crear(req);
    }

    /** CU-21 / CU-32: actualizar ficha. */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ENCARGADO','ADMIN')")
    public RecintoResponse actualizar(@AuthenticationPrincipal AppUserDetails user,
                                      @PathVariable Long id, @Valid @RequestBody RecintoRequest req) {
        return recintoService.actualizar(user, id, req);
    }

    /** CU-22: estado en tiempo real. */
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ENCARGADO','ADMIN')")
    public RecintoResponse cambiarEstado(@AuthenticationPrincipal AppUserDetails user,
                                         @PathVariable Long id, @Valid @RequestBody EstadoRequest req) {
        return recintoService.cambiarEstado(user, id, req.estado());
    }

    /** CU-32: activar / desactivar nodo. */
    @PatchMapping("/{id}/activo")
    @PreAuthorize("hasRole('ADMIN')")
    public RecintoResponse cambiarActivo(@PathVariable Long id, @RequestParam boolean valor) {
        return recintoService.cambiarActivo(id, valor);
    }

    /** CU-23: programar apertura especial. */
    @PostMapping("/{id}/bloques")
    @PreAuthorize("hasAnyRole('ENCARGADO','ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public BloqueResponse crearBloque(@AuthenticationPrincipal AppUserDetails user,
                                      @PathVariable Long id, @Valid @RequestBody BloqueRequest req) {
        return recintoService.crearBloque(user, id, req);
    }

    @DeleteMapping("/{id}/bloques/{bloqueId}")
    @PreAuthorize("hasAnyRole('ENCARGADO','ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarBloque(@AuthenticationPrincipal AppUserDetails user,
                               @PathVariable Long id, @PathVariable Long bloqueId) {
        recintoService.eliminarBloque(user, id, bloqueId);
    }
}
