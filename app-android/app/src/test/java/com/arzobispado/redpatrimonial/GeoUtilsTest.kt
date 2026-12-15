package com.arzobispado.redpatrimonial

import com.arzobispado.redpatrimonial.model.EstadoRecinto
import com.arzobispado.redpatrimonial.model.MedioTraslado
import com.arzobispado.redpatrimonial.model.Recinto
import com.arzobispado.redpatrimonial.util.GeoUtils
import org.junit.Assert.*
import org.junit.Test

class GeoUtilsTest {

    private fun r(id: Long, lat: Double, lng: Double, estado: EstadoRecinto = EstadoRecinto.ABIERTO) =
        Recinto(id = id, nombre = "R$id", latitud = lat, longitud = lng, estado = estado)

    @Test
    fun distanciaCatedralSanFranciscoEsMenorAUnKm() {
        val d = GeoUtils.distanciaKm(-33.4378, -70.6504, -33.4446, -70.6489)
        assertTrue(d in 0.6..0.9)
    }

    @Test
    fun ordenaPorVecinoMasCercano() {
        val orden = GeoUtils.ordenarVecinoMasCercano(listOf(r(1, 0.0, 0.0), r(2, 0.0, 1.0), r(3, 0.0, 0.1)))
        assertEquals(listOf(1L, 3L, 2L), orden.map { it.id })
    }

    @Test
    fun calculaTiempoTotalConPermanencia() {
        val ruta = GeoUtils.calcularRuta(
            listOf(r(1, -33.4378, -70.6504), r(2, -33.4446, -70.6489)), MedioTraslado.A_PIE, optimizar = false
        )
        assertEquals(2, ruta.paradas.size)
        assertEquals(0, ruta.paradas[0].minutosDesdeAnterior)
        assertEquals(2 * GeoUtils.MINUTOS_POR_PARADA + ruta.paradas[1].minutosDesdeAnterior, ruta.duracionEstimadaMin)
    }

    @Test
    fun advierteRecintoCerrado() {
        val ruta = GeoUtils.calcularRuta(
            listOf(r(1, -33.43, -70.65), r(2, -33.44, -70.65, EstadoRecinto.CERRADO)), MedioTraslado.AUTO, optimizar = false
        )
        assertEquals(1, ruta.advertencias.size)
    }

    @Test
    fun autoEsMasRapidoQueCaminar() {
        assertTrue(GeoUtils.minutosTraslado(3.0, MedioTraslado.AUTO) < GeoUtils.minutosTraslado(3.0, MedioTraslado.A_PIE))
    }
}
