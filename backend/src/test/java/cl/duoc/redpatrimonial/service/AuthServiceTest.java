package cl.duoc.redpatrimonial.service;

import cl.duoc.redpatrimonial.dto.AuthDtos.AuthResponse;
import cl.duoc.redpatrimonial.dto.AuthDtos.RegisterRequest;
import cl.duoc.redpatrimonial.exception.BusinessException;
import cl.duoc.redpatrimonial.model.Rol;
import cl.duoc.redpatrimonial.model.Usuario;
import cl.duoc.redpatrimonial.repository.UsuarioRepository;
import cl.duoc.redpatrimonial.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private UsuarioRepository repo;
    private AuthService service;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @BeforeEach
    void setUp() {
        repo = mock(UsuarioRepository.class);
        JwtService jwt = new JwtService("clave-de-pruebas-unitarias-de-32-caracteres!!", 60000);
        service = new AuthService(repo, encoder, mock(AuthenticationManager.class), jwt);
        when(repo.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
    }

    @Test
    void registraTuristaConPasswordEncriptadaYDevuelveToken() {
        AuthResponse r = service.registrar(new RegisterRequest("Ana", "ANA@demo.cl", "secreta1", Rol.TURISTA, null));

        assertThat(r.token()).isNotBlank();
        assertThat(r.usuario().email()).isEqualTo("ana@demo.cl");
        verify(repo).save(argThat(u -> encoder.matches("secreta1", u.getPassword())));
    }

    @Test
    void noPermiteAutoregistrarseComoAdmin() {
        assertThatThrownBy(() -> service.registrar(
                new RegisterRequest("X", "x@demo.cl", "secreta1", Rol.ADMIN, null)))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void rechazaCorreoDuplicado() {
        when(repo.existsByEmailIgnoreCase("ana@demo.cl")).thenReturn(true);
        assertThatThrownBy(() -> service.registrar(
                new RegisterRequest("Ana", "ana@demo.cl", "secreta1", Rol.TURISTA, null)))
                .hasMessageContaining("ya está registrado");
    }

    @Test
    void docenteDebeIndicarInstitucion() {
        assertThatThrownBy(() -> service.registrar(
                new RegisterRequest("Profe", "p@demo.cl", "secreta1", Rol.DOCENTE, " ")))
                .isInstanceOf(BusinessException.class);
    }
}
