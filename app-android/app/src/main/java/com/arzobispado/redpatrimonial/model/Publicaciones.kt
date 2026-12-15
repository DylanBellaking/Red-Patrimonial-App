package com.arzobispado.redpatrimonial.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Evento cultural o litúrgico (CU-11, CU-24). fechaHora ISO: 2026-12-01T19:00:00 */
@Entity(tableName = "eventos")
data class Evento(
    @PrimaryKey val id: Long = 0,
    val recintoId: Long = 0,
    val recintoNombre: String = "",
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val titulo: String = "",
    val tipo: TipoEvento = TipoEvento.CULTURAL,
    val fechaHora: String = "",
    val descripcion: String? = null,
    val imagenUrl: String? = null,
    val oculto: Boolean = false
)

/** Aviso sobre el mapa (CU-25). */
@Entity(tableName = "avisos")
data class Aviso(
    @PrimaryKey val id: Long = 0,
    val recintoId: Long = 0,
    val recintoNombre: String = "",
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val tipo: TipoAviso = TipoAviso.INFORMATIVO,
    val mensaje: String = "",
    val vigenteHasta: String = "",
    val oculto: Boolean = false,
    val creadoEn: String? = null
)
