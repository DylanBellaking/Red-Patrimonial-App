package com.arzobispado.redpatrimonial.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Notificación del usuario (CU-15). La crea el backend (tabla "notificaciones" en MySQL)
 * cuando hay un evento o apertura en un favorito, una respuesta a una visita o un recorrido asignado.
 * mostrada = true cuando ya se mostró como notificación del teléfono (solo local).
 */
@Entity(tableName = "notificaciones")
data class Notificacion(
    @PrimaryKey val id: Long = 0,
    val titulo: String = "",
    val mensaje: String = "",
    val recintoId: Long? = null,
    val leida: Boolean = false,
    val creadoEn: String = "",
    val mostrada: Boolean = false
)
