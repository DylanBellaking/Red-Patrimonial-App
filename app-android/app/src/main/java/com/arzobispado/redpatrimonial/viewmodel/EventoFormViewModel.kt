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

/** Publicar / editar evento (CU-24, CU-26). eventoId = -1 → nuevo. */
class EventoFormViewModel(
    savedState: SavedStateHandle,
    private val auth: AuthRepository,
    private val repo: PatrimonioRepository
) : BaseViewModel() {
    private val eventoId: Long = savedState.get<Long>("eventoId") ?: -1L
    private var original by mutableStateOf<Evento?>(null)
    val esNuevo get() = original == null

    var titulo by mutableStateOf("")
    var tipo by mutableStateOf(TipoEvento.CULTURAL)
    var fecha by mutableStateOf("")
    var hora by mutableStateOf("")
    var descripcion by mutableStateOf("")
    var imagen by mutableStateOf<String?>(null)

    /** Sube una foto de la galería al backend (POST multipart api/imagenes) y usa su URL. */
    fun subirImagen(bytes: ByteArray, tipoMime: String) {
        viewModelScope.launch {
            procesando = true
            val (url, texto) = repo.subirImagenEvento(bytes, tipoMime)
            procesando = false
            if (url != null) imagen = url
            mensaje = texto
        }
    }
    var errores by mutableStateOf<Map<String, String>>(emptyMap())
        private set

    init {
        if (eventoId > 0 || eventoId < -1) viewModelScope.launch {
            repo.evento(eventoId).firstOrNull()?.let { e ->
                original = e
                titulo = e.titulo; tipo = e.tipo; descripcion = e.descripcion ?: ""; imagen = e.imagenUrl
                Fechas.parseFechaHora(e.fechaHora)?.let {
                    fecha = it.toLocalDate().toString(); hora = Fechas.horaTexto(it.hour, it.minute)
                }
            }
        }
    }

    fun guardar(onOk: () -> Unit) {
        val fh = Fechas.unir(fecha, hora)
        val e = buildMap<String, String> {
            Validaciones.requerido(titulo, "El título")?.let { put("titulo", it) }
            if (fh == null) put("fecha", "Seleccione fecha y hora")
            else if (!Fechas.esFutura(fh)) put("fecha", "El evento debe ser en el futuro")
        }
        errores = e
        if (e.isNotEmpty() || fh == null) return
        ejecutar(onOk) {
            val s = auth.sesion.first()
            val recinto = s?.recintoId?.let { repo.recinto(it).first() }
            if (recinto == null) Resultado.Error("Su cuenta no tiene un recinto asignado")
            else {
                val base = original ?: Evento(recintoId = recinto.id, recintoNombre = recinto.nombre,
                    latitud = recinto.latitud, longitud = recinto.longitud)
                repo.guardarEvento(base.copy(titulo = titulo.trim(), tipo = tipo, fechaHora = fh,
                    descripcion = descripcion.ifBlank { null }, imagenUrl = imagen))
            }
        }
    }
}
