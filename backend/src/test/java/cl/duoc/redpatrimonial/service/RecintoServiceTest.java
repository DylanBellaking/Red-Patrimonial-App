package cl.duoc.redpatrimonial.service;

import cl.duoc.redpatrimonial.exception.ForbiddenException;
import cl.duoc.redpatrimonial.model.Recinto;
import cl.duoc.redpatrimonial.model.Rol;
import cl.duoc.redpatrimonial.model.Usuario;
import cl.duoc.redpatrimonial.security.AppUserDetails;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RecintoServiceTest {

    private AppUserDetails usuario(Rol rol, Long recintoId) {
        Recinto r = recintoId == null ? null : Recinto.builder().id(recintoId).build();
        return new AppUserDetails(Usuario.builder().id(1L).email("u@demo.cl").password("x")
                .rol(rol).recinto(r).build());
    }

    @Test
    void encargadoPuedeEditarSoloSuRecinto() {
        assertThatCode(() -> RecintoService.verificarPermiso(usuario(Rol.ENCARGADO, 5L), 5L))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> RecintoService.verificarPermiso(usuario(Rol.ENCARGADO, 5L), 6L))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void adminPuedeEditarCualquierRecinto() {
        assertThatCode(() -> RecintoService.verificarPermiso(usuario(Rol.ADMIN, null), 99L))
                .doesNotThrowAnyException();
    }

    @Test
    void turistaNoPuedeEditar() {
        assertThatThrownBy(() -> RecintoService.verificarPermiso(usuario(Rol.TURISTA, null), 1L))
                .isInstanceOf(ForbiddenException.class);
    }
}
