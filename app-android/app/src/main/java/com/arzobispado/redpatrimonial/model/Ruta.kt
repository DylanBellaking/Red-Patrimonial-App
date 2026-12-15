package com.arzobispado.redpatrimonial.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Parada de una ruta (lista dentro de Ruta). */
data class Parada(
    val orden: Int = 0,
    val recintoId: Long = 0,
    val recintoNombre: String = "",
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val estado: EstadoRecinto = EstadoRecinto.ABIERTO,
    val minutosDesdeAnterior: Int = 0
)

/** Ruta patrimonial: oficial (CU-13, CU-34) o personal del usuario (CU-12). */
@Entity(tableName = "rutas")
data class Ruta(
    @PrimaryKey val id: Long = 0,
    val nombre: String = "",
    val descripcion: String? = null,
    val oficial: Boolean = false,
    val publicada: Boolean = true,
    val medio: MedioTraslado = MedioTraslado.A_PIE,
    val duracionEstimadaMin: Int = 0,
    val distanciaKm: Double = 0.0,
    val paradas: List<Parada> = emptyList(),
    val advertencias: List<String> = emptyList()
)

/** Progreso al seguir una ruta (CU-13: si se abandona, se guarda el avance). */
@Entity(tableName = "progreso_rutas")
data class ProgresoRuta(
    @PrimaryKey val rutaId: Long,
    val visitadas: List<Long> = emptyList(),
    val enCurso: Boolean = true
)
