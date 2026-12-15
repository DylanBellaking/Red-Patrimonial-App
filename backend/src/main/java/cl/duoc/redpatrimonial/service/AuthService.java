package cl.duoc.redpatrimonial.service;

import cl.duoc.redpatrimonial.dto.AuthDtos.*;
import cl.duoc.redpatrimonial.exception.BusinessException;
import cl.duoc.redpatrimonial.exception.NotFoundException;
import cl.duoc.redpatrimonial.model.Rol;
import cl.duoc.redpatrimonial.model.Usuario;
import cl.duoc.redpatrimonial.repository.UsuarioRepository;
import cl.duoc.redpatrimonial.security.AppUserDetails;
import cl.duoc.redpatrimonial.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/** CU-01 Registrarse, CU-02 Iniciar sesión, CU-03 Gestionar perfil. */
@Service
@RequiredArgsConstructor
public class AuthService {

    /** Solo estos roles pueden crear su cuenta; Encargado/Guía/Admin los habilita el Admin (CU-33). */
    private static final Set<Rol> ROLES_AUTOREGISTRO = Set.of(Rol.TURISTA, Rol.DOCENTE);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse registrar(RegisterRequest req) {
        if (!ROLES_AUTOREGISTRO.contains(req.rol())) {
            throw new BusinessException("Solo se pueden registrar perfiles Turista o Docente");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(req.email())) {
            throw new BusinessException("El correo ya está registrado");
        }
        if (req.rol() == Rol.DOCENTE && (req.institucion() == null || req.institucion().isBlank())) {
            throw new BusinessException("El perfil Docente debe indicar su colegio o institución");
        }
        Usuario u = Usuario.builder()
                .nombre(req.nombre().trim())
                .email(req.email().trim().toLowerCase())
                .password(passwordEncoder.encode(req.password()))
                .rol(req.rol())
                .institucion(req.institucion())
                .build();
        usuarioRepository.save(u);
        AppUserDetails details = new AppUserDetails(u);
        return new AuthResponse(jwtService.generarToken(details), UsuarioResponse.from(u));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email().trim().toLowerCase(), req.password()));
        AppUserDetails details = (AppUserDetails) auth.getPrincipal();
        Usuario u = usuarioRepository.findById(details.getId())
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        return new AuthResponse(jwtService.generarToken(details), UsuarioResponse.from(u));
    }

    /**
     * Renueva el token antes de que venza (la app lo llama al abrirse con una sesión guardada).
     * Si la cuenta fue desactivada por el Admin, ya no se renueva.
     */
    @Transactional(readOnly = true)
    public AuthResponse renovar(Long usuarioId) {
        Usuario u = buscar(usuarioId);
        if (!u.isActivo()) throw new BusinessException("La cuenta está desactivada");
        return new AuthResponse(jwtService.generarToken(new AppUserDetails(u)), UsuarioResponse.from(u));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse perfil(Long usuarioId) {
        return UsuarioResponse.from(buscar(usuarioId));
    }

    @Transactional
    public UsuarioResponse actualizarPerfil(Long usuarioId, PerfilUpdateRequest req) {
        Usuario u = buscar(usuarioId);
        u.setNombre(req.nombre().trim());
        u.setInstitucion(req.institucion());
        if (req.notificaciones() != null) u.setNotificaciones(req.notificaciones());
        return UsuarioResponse.from(u);
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
    }
}
