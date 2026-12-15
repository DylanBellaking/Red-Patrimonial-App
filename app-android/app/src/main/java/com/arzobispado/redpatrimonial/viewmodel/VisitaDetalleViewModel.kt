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
 * Detalle de una visita con acciones según el rol:
 * Docente cancela/modifica (CU-20), Encargado responde y asigna guía (CU-27, CU-29),
 * Guía confirma o rechaza (CU-31).
 */
class VisitaDetalleViewModel(
    savedState: SavedStateHandle,
    auth: AuthRepository,
    private val agenda: AgendaRepository
) : BaseViewModel() {
    val visitaId: Long = checkNotNull(savedState.get<Long>("visitaId"))
    val sesion = auth.sesion.estado(null)
    val visita: StateFlow<Visita?> = agenda.visita(visitaId).estado(null)

    var guias by mutableStateOf<List<Guia>?>(null)
        private set

    fun cancelar(v: Visita) = ejecutar { agenda.cancelarVisita(v) }

    fun responder(v: Visita, aceptar: Boolean, motivo: String?, nuevaFechaHora: String?) =
        ejecutar { agenda.responderVisita(v, aceptar, motivo, nuevaFechaHora) }

    fun cargarGuias(v: Visita) {
        viewModelScope.launch {
            guias = agenda.guiasDisponibles(v.recintoId, v.fechaHora, v.id)
            if (guias.isNullOrEmpty()) mensaje = "No hay guías disponibles en ese horario (se informará al docente)"
        }
    }

    fun asignar(v: Visita, g: Guia) = ejecutar({ guias = null }) { agenda.asignarGuia(v, g) }

    fun confirmar(v: Visita, confirmar: Boolean) = ejecutar { agenda.confirmarRecorrido(v, confirmar) }
}
