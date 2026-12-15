package cl.duoc.redpatrimonial.controller;

import cl.duoc.redpatrimonial.dto.AuthDtos.AsignarRolRequest;
import cl.duoc.redpatrimonial.dto.AuthDtos.UsuarioResponse;
import cl.duoc.redpatrimonial.model.Rol;
import cl.duoc.redpatrimonial.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** CU-33 Gestionar encargados y roles. */
@RestController
@RequestMapping("/api/admin/usuarios")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UsuarioService usuarioService;

    @GetMapping
    public List<UsuarioResponse> listar(@RequestParam(required = false) Rol rol) {
        return usuarioService.listar(rol);
    }

    @PatchMapping("/{id}/rol")
    public UsuarioResponse asignarRol(@PathVariable Long id, @Valid @RequestBody AsignarRolRequest req) {
        return usuarioService.asignarRol(id, req);
    }

    @PatchMapping("/{id}/activo")
    public UsuarioResponse activo(@PathVariable Long id, @RequestParam boolean valor) {
        return usuarioService.cambiarActivo(id, valor);
    }
}
