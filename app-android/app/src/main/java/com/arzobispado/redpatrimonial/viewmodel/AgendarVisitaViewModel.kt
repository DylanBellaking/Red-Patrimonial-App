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

/**
 * Agendar visita grupal (CU-17) + solicitar guía (CU-18) + modificar (CU-20).
 * Argumentos: recintoId, visitaId (edición) y salidaId (opcionales, -1 = ninguno).
 */
class AgendarVisitaViewModel(
    savedState: SavedStateHandle,
    private val auth: AuthRepository,
    private val agenda: AgendaRepository,
    private val patrimonio: PatrimonioRepository
) : BaseViewModel() {
    private val visitaId: Long = savedState.get<Long>("visitaId") ?: -1L
    private val salidaId: Long? = savedState.get<Long>("salidaId")?.takeIf { it > 0 }
    val esEdicion get() = visitaId > 0

    val sesion = auth.sesion.estado(null)
    val recintos: StateFlow<List<Recinto>> = patrimonio.recintos().estado(emptyList())

    /** Recinto elegido: estado Compose para la UI y Flow para observar sus bloques horarios. */
    var recintoId by mutableStateOf(savedState.get<Long>("recintoId")?.takeIf { it > 0 })
        private set
    private val recintoSeleccionado = MutableStateFlow(recintoId)

    var fecha by mutableStateOf("")
    var hora by mutableStateOf("")
    var grupo by mutableStateOf("")
    var comentario by mutableStateOf("")
    var requiereGuia by mutableStateOf(false)
    var guiasDisponibles by mutableStateOf<List<Guia>?>(null)
        private set
    var errores by mutableStateOf<Map<String, String>>(emptyMap())
        private set

    /** Bloques de apertura especial del recinto elegido (ayuda a escoger horario). */
    val bloquesRecinto: StateFlow<List<BloqueHorario>> = recintoSeleccionado
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else patrimonio.bloques(id) }
        .estado(emptyList())

    private var visitaOriginal: Visita? = null

    init {
        if (esEdicion) viewModelScope.launch {
            agenda.visita(visitaId).firstOrNull()?.let { v ->
                visitaOriginal = v
                seleccionarRecinto(v.recintoId)
                Fechas.parseFechaHora(v.fechaHora)?.let {
                    fecha = it.toLocalDate().toString()
                    hora = Fechas.horaTexto(it.hour, it.minute)
                }
                grupo = v.tamanoGrupo.toString()
                comentario = v.comentario ?: ""
                requiereGuia = v.requiereGuia
            }
        }
    }

    fun seleccionarRecinto(id: Long) {
        recintoId = id
        recintoSeleccionado.value = id
        guiasDisponibles = null
    }

    /** CU-18: muestra guías disponibles para la fecha elegida. */
    fun buscarGuias() {
        val id = recintoId ?: return
        val fh = Fechas.unir(fecha, hora) ?: run { mensaje = "Elige fecha y hora para ver guías"; return }
        viewModelScope.launch {
            val lista = agenda.guiasDisponibles(id, fh, visitaOriginal?.id)
            guiasDisponibles = lista
            if (lista.isEmpty()) mensaje = "No hay guías disponibles: puedes continuar sin guía o cambiar la fecha"
        }
    }

    fun enviar(onOk: () -> Unit) {
        val fh = Fechas.unir(fecha, hora)
        val id = recintoId
        val e = buildMap<String, String> {
            if (id == null) put("recinto", "Seleccione un recinto")
            if (fh == null) put("fecha", "Seleccione fecha y hora")
            else if (!Fechas.esFutura(fh)) put("fecha", "La fecha debe ser futura")
            Validaciones.enteroEnRango(grupo, 1, 200, "El tamaño del grupo")?.let { put("grupo", it) }
        }
        errores = e
        if (e.isNotEmpty() || fh == null || id == null) return
        val original = visitaOriginal
        ejecutar(onOk) {
            if (original != null) {
                agenda.modificarVisita(original, fh, grupo.toInt(), comentario.ifBlank { null }, requiereGuia)
            } else {
                val s = auth.sesion.first()
                val recinto = patrimonio.recinto(id).first()
                if (s == null || recinto == null) Resultado.Error("No se pudo cargar la sesión o el recinto")
                else agenda.solicitarVisita(s, recinto, fh, grupo.toInt(), comentario.ifBlank { null }, requiereGuia, salidaId)
            }
        }
    }
}
