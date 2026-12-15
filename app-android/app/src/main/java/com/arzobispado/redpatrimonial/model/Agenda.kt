package com.arzobispado.redpatrimonial.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Plan de salida pedagógica (CU-16). */
@Entity(tableName = "salidas")
data class SalidaPedagogica(
    @PrimaryKey val id: Long = 0,
    val nombre: String = "",
    val fecha: String = "",
    val tamanoGrupo: Int = 0,
    val objetivo: String? = null,
    val rutaId: Long? = null,
    val rutaNombre: String? = null,
    val duracionTotalMin: Int? = null,
    val advertencias: List<String> = emptyList()
)

/** Visita grupal (CU-17 a CU-20, CU-27, CU-29 a CU-31). */
@Entity(tableName = "visitas")
data class Visita(
    @PrimaryKey val id: Long = 0,
    val recintoId: Long = 0,
    val recintoNombre: String = "",
    val docenteId: Long = 0,
    val docenteNombre: String = "",
    val institucion: String? = null,
    val fechaHora: String = "",
    val tamanoGrupo: Int = 0,
    val comentario: String? = null,
    val requiereGuia: Boolean = false,
    val estado: EstadoVisita = EstadoVisita.PENDIENTE,
    val motivoRechazo: String? = null,
    val guiaId: Long? = null,
    val guiaNombre: String? = null,
    val estadoAsignacion: EstadoAsignacion = EstadoAsignacion.SIN_GUIA,
    val salidaId: Long? = null,
    val latitud: Double = 0.0,
    val longitud: Double = 0.0
)

/** Guía voluntario (datos simulados, CU-28). */
@Entity(tableName = "guias")
data class Guia(
    @PrimaryKey val id: Long = 0,
    val nombre: String = "",
    val idiomas: String? = null,
    val disponibilidad: String? = null,
    val activo: Boolean = true,
    val recintoId: Long = 0,
    val usuarioId: Long? = null
)
