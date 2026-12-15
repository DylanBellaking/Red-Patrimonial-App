package com.arzobispado.redpatrimonial.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Usuario de la red (para la gestión del Administrador, CU-33). */
@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey val id: Long = 0,
    val nombre: String = "",
    val email: String = "",
    val rol: Rol = Rol.TURISTA,
    val institucion: String? = null,
    val recintoId: Long? = null,
    val recintoNombre: String? = null,
    val activo: Boolean = true
)

/**
 * Sesión activa guardada en Room (tabla "sesion", una sola fila): sigue abierta al volver a la app.
 * modoDemo = true cuando se inició sesión sin backend (cuentas demo locales).
 */
@Entity(tableName = "sesion")
data class Sesion(
    @PrimaryKey val id: Int = 1,
    val token: String = "",
    val usuarioId: Long = 0,
    val nombre: String = "",
    val email: String = "",
    val rol: Rol = Rol.TURISTA,
    val institucion: String? = null,
    val recintoId: Long? = null,
    val recintoNombre: String? = null,
    val notificaciones: Boolean = true,
    val modoDemo: Boolean = false,
    val ultimaSincronizacion: String? = null
)
