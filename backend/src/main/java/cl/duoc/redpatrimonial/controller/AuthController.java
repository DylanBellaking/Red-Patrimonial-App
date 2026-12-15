package cl.duoc.redpatrimonial.controller;

import cl.duoc.redpatrimonial.dto.AuthDtos.*;
import cl.duoc.redpatrimonial.security.AppUserDetails;
import cl.duoc.redpatrimonial.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registrar(@Valid @RequestBody RegisterRequest req) {
        return authService.registrar(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    /** Renueva el JWT de la sesión actual (refresh). Requiere un token vigente. */
    @PostMapping("/refresh")
    public AuthResponse renovar(@AuthenticationPrincipal AppUserDetails user) {
        return authService.renovar(user.getId());
    }

    @GetMapping("/me")
    public UsuarioResponse me(@AuthenticationPrincipal AppUserDetails user) {
        return authService.perfil(user.getId());
    }

    @PutMapping("/me")
    public UsuarioResponse actualizarPerfil(@AuthenticationPrincipal AppUserDetails user,
                                            @Valid @RequestBody PerfilUpdateRequest req) {
        return authService.actualizarPerfil(user.getId(), req);
    }
}
