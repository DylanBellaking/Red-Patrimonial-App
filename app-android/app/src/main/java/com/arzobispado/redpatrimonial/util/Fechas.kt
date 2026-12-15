package com.arzobispado.redpatrimonial.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Las fechas viajan como texto ISO (igual que el backend). Aquí se formatean para mostrar. */
object Fechas {
    private val locale = Locale("es", "CL")
    private val fechaCorta = DateTimeFormatter.ofPattern("EEE d MMM", locale)
    private val fechaLarga = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM yyyy", locale)
    private val hora = DateTimeFormatter.ofPattern("HH:mm", locale)

    /** Siempre con segundos: 2026-12-01T10:00:00 (permite comparar fechas como texto). */
    fun iso(fechaHora: LocalDateTime): String =
        fechaHora.withNano(0).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)

    fun ahoraIso(): String = iso(LocalDateTime.now())
    fun hoyIso(): String = LocalDate.now().toString()

    fun parseFechaHora(iso: String): LocalDateTime? = runCatching { LocalDateTime.parse(iso) }.getOrNull()

    fun fechaHoraLegible(iso: String?): String {
        val f = iso?.let { parseFechaHora(it) } ?: return iso ?: ""
        return "${f.format(fechaCorta)} · ${f.format(hora)}"
    }

    fun fechaLegible(isoFecha: String?): String =
        runCatching { LocalDate.parse(isoFecha).format(fechaLarga) }.getOrDefault(isoFecha ?: "")

    fun horaLegible(isoHora: String?): String =
        runCatching { LocalTime.parse(isoHora).format(hora) }.getOrDefault(isoHora ?: "")

    /** Une fecha (yyyy-MM-dd) y hora (HH:mm) en ISO para la API. */
    fun unir(fecha: String, horaTexto: String): String? = runCatching {
        iso(LocalDateTime.of(LocalDate.parse(fecha), LocalTime.parse(horaTexto)))
    }.getOrNull()

    fun esFutura(iso: String): Boolean = parseFechaHora(iso)?.isAfter(LocalDateTime.now()) ?: false

    /** Milisegundos (DatePicker) → yyyy-MM-dd. El DatePicker entrega UTC. */
    fun millisAFecha(millis: Long): String =
        java.time.Instant.ofEpochMilli(millis).atZone(java.time.ZoneOffset.UTC).toLocalDate().toString()

    fun horaTexto(h: Int, m: Int): String = "%02d:%02d".format(h, m)
}
