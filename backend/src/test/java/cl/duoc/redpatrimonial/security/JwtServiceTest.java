package cl.duoc.redpatrimonial.security;

import cl.duoc.redpatrimonial.model.Rol;
import cl.duoc.redpatrimonial.model.Usuario;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private final JwtService jwt = new JwtService("clave-de-pruebas-unitarias-de-32-caracteres!!", 60000);

    @Test
    void generaYValidaToken() {
        Usuario u = Usuario.builder().id(7L).email("t@demo.cl").password("x").rol(Rol.TURISTA).build();
        String token = jwt.generarToken(new AppUserDetails(u));
        assertThat(jwt.validarYObtenerEmail(token)).isEqualTo("t@demo.cl");
    }

    @Test
    void tokenAlteradoEsInvalido() {
        Usuario u = Usuario.builder().id(7L).email("t@demo.cl").password("x").rol(Rol.TURISTA).build();
        String token = jwt.generarToken(new AppUserDetails(u)) + "x";
        assertThat(jwt.validarYObtenerEmail(token)).isNull();
    }
}
