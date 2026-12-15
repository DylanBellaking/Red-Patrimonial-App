package cl.duoc.redpatrimonial.service;

import cl.duoc.redpatrimonial.dto.RutaDtos.RutaResponse;
import cl.duoc.redpatrimonial.model.EstadoRecinto;
import cl.duoc.redpatrimonial.model.MedioTraslado;
import cl.duoc.redpatrimonial.model.Recinto;
import cl.duoc.redpatrimonial.model.TipoRecinto;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RutaServiceTest {

    private final RutaService service = new RutaService(null, null, null);

    private Recinto recinto(long id, String nombre, double lat, double lng, EstadoRecinto estado) {
        return Recinto.builder().id(id).nombre(nombre).tipo(TipoRecinto.TEMPLO).direccion("x")
                .latitud(lat).longitud(lng).estado(estado).build();
    }

    @Test
    void calculaTiempoTotalIncluyendoPermanenciaEnParadas() {
        RutaResponse r = service.construir(null, "Prueba", null, false, false, MedioTraslado.A_PIE, List.of(
                recinto(1, "A", -33.4378, -70.6504, EstadoRecinto.ABIERTO),
                recinto(2, "B", -33.4446, -70.6489, EstadoRecinto.ABIERTO)));

        assertThat(r.paradas()).hasSize(2);
        assertThat(r.paradas().get(0).minutosDesdeAnterior()).isZero();
        assertThat(r.paradas().get(1).minutosDesdeAnterior()).isPositive();
        assertThat(r.duracionEstimadaMin())
                .isEqualTo(2 * RutaService.MINUTOS_POR_PARADA + r.paradas().get(1).minutosDesdeAnterior());
        assertThat(r.advertencias()).isEmpty();
    }

    @Test
    void adviertePorRecintosCerrados() {
        RutaResponse r = service.construir(null, "Prueba", null, false, false, null, List.of(
                recinto(1, "Abierto", -33.43, -70.65, EstadoRecinto.ABIERTO),
                recinto(2, "Cerrado", -33.44, -70.65, EstadoRecinto.CERRADO)));

        assertThat(r.medio()).isEqualTo(MedioTraslado.A_PIE);
        assertThat(r.advertencias()).singleElement().asString().contains("Cerrado");
    }
}
