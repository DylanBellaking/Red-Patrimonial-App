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

/** Panel del Encargado de recinto (CU-21 a CU-29). */
class EncargadoViewModel(
    auth: AuthRepository,
    private val patrimonio: PatrimonioRepository,
    private val agenda: AgendaRepository
) : BaseViewModel() {

    val sesion = auth.sesion.estado(null)
    private val recintoIdFlow: Flow<Long?> = auth.sesion.map { it?.recintoId }.distinctUntilChanged()

    val recinto: StateFlow<Recinto?> = recintoIdFlow
        .flatMapLatest { id -> if (id == null) flowOf(null) else patrimonio.recinto(id) }.estado(null)
    val solicitudes: StateFlow<List<Visita>> = recintoIdFlow
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else agenda.visitasRecinto(id) }.estado(emptyList())
    val guias: StateFlow<List<Guia>> = recintoIdFlow
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else agenda.guias(id) }.estado(emptyList())
    val eventos: StateFlow<List<Evento>> = recintoIdFlow
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else patrimonio.eventosDeRecinto(id) }.estado(emptyList())
    val avisos: StateFlow<List<Aviso>> = recintoIdFlow
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else patrimonio.avisosDeRecinto(id) }.estado(emptyList())
    val bloques: StateFlow<List<BloqueHorario>> = recintoIdFlow
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else patrimonio.bloques(id) }.estado(emptyList())

    var filtroSolicitudes by mutableStateOf<EstadoVisita?>(EstadoVisita.PENDIENTE)
    var pestanaPublicaciones by mutableStateOf(0)

    init {
        viewModelScope.launch { patrimonio.refrescarPublicaciones(esAdmin = false) }
    }

    // ---- CU-22: estado en tiempo real ----
    fun cambiarEstado(r: Recinto, estado: EstadoRecinto) = ejecutar { patrimonio.cambiarEstado(r, estado) }

    // ---- CU-23: apertura especial ----
    var bloqueFecha by mutableStateOf("")
    var bloqueInicio by mutableStateOf("")
    var bloqueFin by mutableStateOf("")
    var bloqueObs by mutableStateOf("")

    fun crearBloque(r: Recinto, onOk: () -> Unit) {
        if (bloqueFecha.isBlank() || bloqueInicio.isBlank() || bloqueFin.isBlank()) {
            mensaje = "Complete fecha, hora de inicio y de término"; return
        }
        ejecutar({
            bloqueFecha = ""; bloqueInicio = ""; bloqueFin = ""; bloqueObs = ""; onOk()
        }) { patrimonio.crearBloque(r.id, bloqueFecha, bloqueInicio, bloqueFin, bloqueObs.ifBlank { null }) }
    }

    fun eliminarBloque(b: BloqueHorario) = ejecutar { patrimonio.eliminarBloque(b) }

    // ---- CU-25: avisos ----
    var avisoTipo by mutableStateOf(TipoAviso.INFORMATIVO)
    var avisoMensaje by mutableStateOf("")
    var avisoHoras by mutableStateOf(6)

    fun crearAviso(r: Recinto, onOk: () -> Unit) {
        if (avisoMensaje.isBlank()) { mensaje = "Escriba el mensaje del aviso"; return }
        if (avisoMensaje.length > 280) { mensaje = "Máximo 280 caracteres"; return }
        val hasta = Fechas.iso(LocalDateTime.now().plusHours(avisoHoras.toLong()))
        ejecutar({ avisoMensaje = ""; onOk() }) { patrimonio.crearAviso(r, avisoTipo, avisoMensaje.trim(), hasta) }
    }

    // ---- CU-26: editar / eliminar publicaciones ----
    fun eliminarEvento(e: Evento) = ejecutar { patrimonio.eliminarEvento(e) }
    fun eliminarAviso(a: Aviso) = ejecutar { patrimonio.eliminarAviso(a) }

    /** Advertencia CU-26: evento con visitas agendadas ese día. */
    fun visitasAfectadas(e: Evento): Int {
        val dia = e.fechaHora.take(10)
        return solicitudes.value.count { it.fechaHora.startsWith(dia) && it.estado != EstadoVisita.CANCELADA }
    }

    // ---- CU-28: guías ----
    fun guardarGuia(g: Guia) {
        if (g.nombre.isBlank()) { mensaje = "El nombre del guía es obligatorio"; return }
        ejecutar { agenda.guardarGuia(g) }
    }

    fun eliminarGuia(g: Guia) = ejecutar { agenda.eliminarGuia(g) }
}
