package com.arzobispado.redpatrimonial.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Ficha patrimonial (CU-08). Es entidad del modelo y a la vez se recibe directo desde
 * la API (mismos nombres de campo). Todos los parámetros tienen valor por defecto
 * para que Gson pueda crear el objeto.
 */
@Entity(tableName = "recintos")
data class Recinto(
    @PrimaryKey val id: Long = 0,
    val nombre: String = "",
    val tipo: TipoRecinto = TipoRecinto.TEMPLO,
    val direccion: String = "",
    val comuna: String? = null,
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val descripcionHistorica: String? = null,
    val horarioRegular: String? = null,
    val estado: EstadoRecinto = EstadoRecinto.CERRADO,
    val imagenes: List<String> = emptyList(),
    val activo: Boolean = true,
    val actualizadoEn: String? = null
)

/** Bloque de apertura especial (CU-23). Fechas en formato ISO: 2026-12-01 / 16:00. */
@Entity(tableName = "bloques")
data class BloqueHorario(
    @PrimaryKey val id: Long = 0,
    val recintoId: Long = 0,
    val fecha: String = "",
    val horaInicio: String = "",
    val horaFin: String = "",
    val observacion: String? = null
)
