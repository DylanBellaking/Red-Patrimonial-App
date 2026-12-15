package com.arzobispado.redpatrimonial

import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.util.Validaciones
import org.junit.Assert.*
import org.junit.Test

class ValidacionesTest {

    @Test
    fun emailValidoEInvalido() {
        assertNull(Validaciones.email("turista@demo.cl"))
        assertNotNull(Validaciones.email("turista@"))
        assertNotNull(Validaciones.email(""))
    }

    @Test
    fun passwordMinimoSeis() {
        assertNotNull(Validaciones.password("123"))
        assertNull(Validaciones.password("Demo1234"))
    }

    @Test
    fun grupoFueraDeRango() {
        assertNotNull(Validaciones.enteroEnRango("0", 1, 200, "Grupo"))
        assertNotNull(Validaciones.enteroEnRango("abc", 1, 200, "Grupo"))
        assertNull(Validaciones.enteroEnRango("30", 1, 200, "Grupo"))
    }

    @Test
    fun coordenadasDePrueba() {
        assertNull(Validaciones.latitud("-33.4378"))
        assertNotNull(Validaciones.latitud("-120"))
        assertNotNull(Validaciones.longitud("x"))
    }

    @Test
    fun unirFechaYHoraEnIso() {
        assertEquals("2026-12-01T10:30:00", Fechas.unir("2026-12-01", "10:30"))
        assertNull(Fechas.unir("", "10:30"))
    }
}
