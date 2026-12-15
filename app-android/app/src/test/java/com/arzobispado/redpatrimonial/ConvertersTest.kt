package com.arzobispado.redpatrimonial

import com.arzobispado.redpatrimonial.data.local.Converters
import com.arzobispado.redpatrimonial.model.EstadoRecinto
import com.arzobispado.redpatrimonial.model.Parada
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Las listas se guardan en Room como texto JSON y deben volver iguales. */
class ConvertersTest {
    private val c = Converters()

    @Test
    fun listaDeTextoIdaYVuelta() {
        val imagenes = listOf("http://10.0.2.2:8080/uploads/recintos/a.jpg", "https://picsum.photos/1")
        assertEquals(imagenes, c.aListaTexto(c.desdeListaTexto(imagenes)))
    }

    @Test
    fun listaDeIdsIdaYVuelta() {
        val ids = listOf(1L, 5L, 12L)
        assertEquals(ids, c.aListaIds(c.desdeListaIds(ids)))
    }

    @Test
    fun paradasIdaYVuelta() {
        val paradas = listOf(Parada(1, 4, "Iglesia de Santo Domingo", -33.43, -70.65, EstadoRecinto.CERRADO, 0),
            Parada(2, 1, "Catedral", -33.43, -70.65, EstadoRecinto.ABIERTO, 12))
        assertEquals(paradas, c.aParadas(c.desdeParadas(paradas)))
    }

    @Test
    fun textoVacioEsListaVacia() {
        assertTrue(c.aListaTexto(null).isEmpty())
        assertTrue(c.aParadas("").isEmpty())
    }
}
