package cl.duoc.redpatrimonial.controller;

import cl.duoc.redpatrimonial.dto.NotificacionDtos.FavoritoRequest;
import cl.duoc.redpatrimonial.dto.NotificacionDtos.FavoritoResponse;
import cl.duoc.redpatrimonial.model.TipoFavorito;
import cl.duoc.redpatrimonial.security.AppUserDetails;
import cl.duoc.redpatrimonial.service.FavoritoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** CU-14 Favoritos de la cuenta. */
@RestController
@RequestMapping("/api/favoritos")
@RequiredArgsConstructor
public class FavoritoController {

    private final FavoritoService favoritoService;

    @GetMapping
    public List<FavoritoResponse> mios(@AuthenticationPrincipal AppUserDetails user) {
        return favoritoService.mios(user);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FavoritoResponse agregar(@AuthenticationPrincipal AppUserDetails user,
                                    @Valid @RequestBody FavoritoRequest req) {
        return favoritoService.agregar(user, req);
    }

    @DeleteMapping("/{tipo}/{refId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitar(@AuthenticationPrincipal AppUserDetails user,
                       @PathVariable TipoFavorito tipo, @PathVariable Long refId) {
        favoritoService.quitar(user, tipo, refId);
    }
}
