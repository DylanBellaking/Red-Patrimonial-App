package cl.duoc.redpatrimonial.util;

import cl.duoc.redpatrimonial.model.MedioTraslado;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class GeoUtilTest {

    @Test
    void distanciaEntreCatedralYSanFranciscoEsCercaDeUnKm() {
        double d = GeoUtil.distanciaKm(-33.4378, -70.6504, -33.4446, -70.6489);
        assertThat(d).isCloseTo(0.77, within(0.1));
    }

    @Test
    void distanciaAlMismoPuntoEsCero() {
        assertThat(GeoUtil.distanciaKm(-33.4, -70.6, -33.4, -70.6)).isZero();
    }

    @Test
    void caminarTomaMasTiempoQueIrEnAuto() {
        int aPie = GeoUtil.minutosTraslado(3.0, MedioTraslado.A_PIE);
        int auto = GeoUtil.minutosTraslado(3.0, MedioTraslado.AUTO);
        assertThat(aPie).isGreaterThan(auto);
        assertThat(aPie).isBetween(52, 53); // 3 km * 1.3 / 4.5 km/h ≈ 52 min
    }

    @Test
    void vecinoMasCercanoOrdenaPorProximidad() {
        var a = new GeoUtil.Punto(1L, 0.0, 0.0);
        var lejano = new GeoUtil.Punto(2L, 0.0, 1.0);
        var cercano = new GeoUtil.Punto(3L, 0.0, 0.1);
        List<GeoUtil.Punto> orden = GeoUtil.ordenarVecinoMasCercano(List.of(a, lejano, cercano), null, null);
        assertThat(orden).extracting(GeoUtil.Punto::id).containsExactly(1L, 3L, 2L);
    }
}
