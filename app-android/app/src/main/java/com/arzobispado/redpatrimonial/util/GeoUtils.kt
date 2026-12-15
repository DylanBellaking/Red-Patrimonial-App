package com.arzobispado.redpatrimonial.util

import com.arzobispado.redpatrimonial.model.EstadoRecinto
import com.arzobispado.redpatrimonial.model.MedioTraslado
import com.arzobispado.redpatrimonial.model.Parada
import com.arzobispado.redpatrimonial.model.Recinto
import com.arzobispado.redpatrimonial.model.Ruta
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** Un punto geográfico (latitud, longitud). */
data class Coordenada(val lat: Double, val lng: Double)

/**
 * Cálculo de distancias y rutas en el teléfono (funciona sin conexión).
 * Usa la misma lógica que el backend (GeoUtil.java).
 */
object GeoUtils {

    /** Plaza de Armas: centro del mapa y punto de referencia de distancias (CU-05, CU-06). */
    const val PLAZA_ARMAS_LAT = -33.4378
    const val PLAZA_ARMAS_LNG = -70.6504

    private const val RADIO_TIERRA_KM = 6371.0
    const val FACTOR_DESVIO = 1.3
    const val MINUTOS_POR_PARADA = 20

    fun distanciaKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2) * sin(dLng / 2)
        return RADIO_TIERRA_KM * 2 * atan2(sqrt(a), sqrt(1 - a))
    }

    fun minutosTraslado(distanciaKm: Double, medio: MedioTraslado): Int =
        ceil(distanciaKm * FACTOR_DESVIO / medio.kmPorHora * 60.0).toInt()

    /** Ordena por "vecino más cercano" desde un punto inicial (o desde el primer recinto). */
    fun ordenarVecinoMasCercano(recintos: List<Recinto>, latInicio: Double? = null, lngInicio: Double? = null): List<Recinto> {
        if (recintos.size < 2) return recintos
        val pendientes = recintos.toMutableList()
        val orden = mutableListOf<Recinto>()
        var lat: Double
        var lng: Double
        if (latInicio == null || lngInicio == null) {
            val primero = pendientes.removeAt(0)
            orden += primero
            lat = primero.latitud; lng = primero.longitud
        } else {
            lat = latInicio; lng = lngInicio
        }
        while (pendientes.isNotEmpty()) {
            val siguiente = pendientes.minBy { distanciaKm(lat, lng, it.latitud, it.longitud) }
            pendientes.remove(siguiente)
            orden += siguiente
            lat = siguiente.latitud; lng = siguiente.longitud
        }
        return orden
    }

    /** CU-12: arma la ruta con tiempos por tramo, total y advertencias. */
    fun calcularRuta(
        recintos: List<Recinto>,
        medio: MedioTraslado,
        optimizar: Boolean,
        latInicio: Double? = null,
        lngInicio: Double? = null,
        nombre: String = "Mi ruta",
        id: Long = 0,
        oficial: Boolean = false,
        descripcion: String? = null
    ): Ruta {
        val ordenados = if (optimizar) ordenarVecinoMasCercano(recintos, latInicio, lngInicio) else recintos
        val paradas = mutableListOf<Parada>()
        val advertencias = mutableListOf<String>()
        var distancia = 0.0
        var minutos = 0
        var anterior: Recinto? = null
        ordenados.forEachIndexed { i, r ->
            val tramo = anterior?.let {
                val d = distanciaKm(it.latitud, it.longitud, r.latitud, r.longitud)
                distancia += d * FACTOR_DESVIO
                minutosTraslado(d, medio)
            } ?: 0
            minutos += tramo + MINUTOS_POR_PARADA
            paradas += Parada(i + 1, r.id, r.nombre, r.latitud, r.longitud, r.estado, tramo)
            if (r.estado == EstadoRecinto.CERRADO) advertencias += "${r.nombre} se encuentra cerrado actualmente"
            if (!r.activo) advertencias += "${r.nombre} está desactivado en la red"
            anterior = r
        }
        return Ruta(
            id = id, nombre = nombre, descripcion = descripcion, oficial = oficial, medio = medio,
            duracionEstimadaMin = minutos, distanciaKm = (distancia * 100).roundToInt() / 100.0,
            paradas = paradas, advertencias = advertencias
        )
    }

    fun formatearDuracion(minutos: Int): String =
        if (minutos < 60) "$minutos min" else "${minutos / 60} h ${minutos % 60} min"

    fun formatearDistancia(km: Double): String =
        if (km < 1) "${(km * 1000).roundToInt()} m" else "%.1f km".format(km)
}
