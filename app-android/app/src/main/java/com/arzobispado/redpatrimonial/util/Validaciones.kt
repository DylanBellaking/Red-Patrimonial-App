package com.arzobispado.redpatrimonial.util

/** Validaciones de formularios (se prueban en test/ValidacionesTest). */
object Validaciones {
    private val EMAIL = Regex("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")

    fun email(valor: String): String? = when {
        valor.isBlank() -> "Ingrese su correo"
        !EMAIL.matches(valor.trim()) -> "Correo no válido"
        else -> null
    }

    fun password(valor: String): String? = when {
        valor.length < 6 -> "Mínimo 6 caracteres"
        else -> null
    }

    fun requerido(valor: String, campo: String): String? =
        if (valor.isBlank()) "$campo es obligatorio" else null

    fun enteroEnRango(valor: String, min: Int, max: Int, campo: String): String? {
        val n = valor.toIntOrNull() ?: return "$campo debe ser un número"
        return if (n !in min..max) "$campo debe estar entre $min y $max" else null
    }

    fun latitud(valor: String): String? {
        val n = valor.trim().replace(',', '.').toDoubleOrNull() ?: return "Latitud no válida"
        return if (n in -90.0..90.0) null else "Latitud fuera de rango"
    }

    fun longitud(valor: String): String? {
        val n = valor.trim().replace(',', '.').toDoubleOrNull() ?: return "Longitud no válida"
        return if (n in -180.0..180.0) null else "Longitud fuera de rango"

    }
}
