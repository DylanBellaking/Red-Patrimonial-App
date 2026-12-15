@file:OptIn(ExperimentalCoroutinesApi::class)

package com.arzobispado.redpatrimonial.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.arzobispado.redpatrimonial.data.repository.AgendaRepository
import com.arzobispado.redpatrimonial.data.repository.AuthRepository
import com.arzobispado.redpatrimonial.data.repository.PatrimonioRepository
import com.arzobispado.redpatrimonial.data.repository.Resultado
import com.arzobispado.redpatrimonial.model.*
import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.util.Validaciones
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime

/** Formulario de ficha de recinto: Encargado edita (CU-21), Admin crea/edita (CU-32). recintoId = -1 → nuevo. */
class RecintoFormViewModel(savedState: SavedStateHandle, private val repo: PatrimonioRepository) : BaseViewModel() {
    private val recintoId: Long = savedState.get<Long>("recintoId") ?: -1L
    val esNuevo get() = recintoId <= 0 && original == null
    private var original by mutableStateOf<Recinto?>(null)

    var nombre by mutableStateOf("")
    var tipo by mutableStateOf(TipoRecinto.TEMPLO)
    var direccion by mutableStateOf("")
    var comuna by mutableStateOf("")
    var latitud by mutableStateOf("")
    var longitud by mutableStateOf("")
    var descripcion by mutableStateOf("")
    var horario by mutableStateOf("")
    var imagenes by mutableStateOf("")
    var errores by mutableStateOf<Map<String, String>>(emptyMap())
        private set

    init {
        if (recintoId != -1L) viewModelScope.launch {
            repo.recinto(recintoId).firstOrNull()?.let { r ->
                original = r
                nombre = r.nombre; tipo = r.tipo; direccion = r.direccion; comuna = r.comuna ?: ""
                latitud = r.latitud.toString(); longitud = r.longitud.toString()
                descripcion = r.descripcionHistorica ?: ""; horario = r.horarioRegular ?: ""
                imagenes = r.imagenes.joinToString("\n")
            }
        }
    }

    /** Solo se pueden subir fotos a un recinto que ya existe en el backend. */
    val puedeSubirFotos get() = (original?.id ?: 0L) > 0L

    /** CU-09 / CU-21: sube la foto elegida en la galería (POST multipart api/recintos/{id}/imagenes). */
    fun subirFoto(bytes: ByteArray, tipoMime: String) {
        val id = original?.id ?: return
        viewModelScope.launch {
            procesando = true
            val r = repo.subirFotoRecinto(id, bytes, tipoMime)
            procesando = false
            mensaje = r.mensaje
            if (r is Resultado.Exito) {
                repo.recinto(id).firstOrNull()?.let { actualizado ->
                    original = actualizado
                    imagenes = actualizado.imagenes.joinToString("\n")
                }
            }
        }
    }

    /** Recurso del teléfono: completa latitud y longitud con el GPS. */
    fun usarUbicacion(lat: Double, lng: Double) {
        latitud = "%.6f".format(java.util.Locale.US, lat)
        longitud = "%.6f".format(java.util.Locale.US, lng)
    }

    fun guardar(onOk: () -> Unit) {
        val e = buildMap<String, String> {
            Validaciones.requerido(nombre, "El nombre")?.let { put("nombre", it) }
            Validaciones.requerido(direccion, "La dirección")?.let { put("direccion", it) }
            Validaciones.latitud(latitud)?.let { put("latitud", it) }
            Validaciones.longitud(longitud)?.let { put("longitud", it) }
        }
        errores = e
        if (e.isNotEmpty()) return
        val base = original ?: Recinto(id = 0)
        val r = base.copy(
            nombre = nombre.trim(), tipo = tipo, direccion = direccion.trim(), comuna = comuna.ifBlank { null },
            latitud = latitud.toDouble(), longitud = longitud.toDouble(),
            descripcionHistorica = descripcion.ifBlank { null }, horarioRegular = horario.ifBlank { null },
            imagenes = imagenes.lines().map { it.trim() }.filter { it.isNotEmpty() }
        )
        ejecutar(onOk) { repo.guardarRecinto(r) }
    }
}
