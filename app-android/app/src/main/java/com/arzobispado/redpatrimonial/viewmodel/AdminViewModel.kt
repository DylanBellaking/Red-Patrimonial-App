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

/** Administrador de la Red (CU-32 a CU-35). */
class AdminViewModel(
    private val patrimonio: PatrimonioRepository,
    private val agenda: AgendaRepository
) : BaseViewModel() {
    val recintos: StateFlow<List<Recinto>> = patrimonio.todosLosRecintos().estado(emptyList())
    val usuarios: StateFlow<List<Usuario>> = agenda.usuarios().estado(emptyList())
    val rutas: StateFlow<List<Ruta>> = patrimonio.rutasOficialesAdmin().estado(emptyList())
    val eventos: StateFlow<List<Evento>> = patrimonio.todosLosEventos().estado(emptyList())
    val avisos: StateFlow<List<Aviso>> = patrimonio.todosLosAvisos().estado(emptyList())

    var pestanaModeracion by mutableStateOf(0)
    var filtroRol by mutableStateOf<Rol?>(null)

    init {
        viewModelScope.launch {
            patrimonio.refrescarPublicaciones(esAdmin = true)
            patrimonio.refrescarRutas(esAdmin = true)
        }
    }

    fun cambiarActivo(r: Recinto) = ejecutar { patrimonio.cambiarActivo(r, !r.activo) }
    fun asignarRol(u: Usuario, rol: Rol, recinto: Recinto?) = ejecutar { agenda.asignarRol(u, rol, recinto) }
    fun moderarEvento(e: Evento) = ejecutar { patrimonio.moderarEvento(e, !e.oculto) }
    fun moderarAviso(a: Aviso) = ejecutar { patrimonio.moderarAviso(a, !a.oculto) }
    fun eliminarRuta(r: Ruta) = ejecutar { patrimonio.eliminarRuta(r) }
    fun publicarRuta(r: Ruta) = ejecutar { patrimonio.guardarRuta(r.copy(publicada = !r.publicada), optimizar = false) }
}
