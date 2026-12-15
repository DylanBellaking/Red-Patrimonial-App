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

/** Docente: mis salidas y visitas (CU-16, CU-19). */
class DocenteViewModel(
    auth: AuthRepository,
    private val agenda: AgendaRepository,
    patrimonio: PatrimonioRepository
) : BaseViewModel() {

    val sesion = auth.sesion.estado(null)
    val salidas: StateFlow<List<SalidaPedagogica>> = agenda.salidas().estado(emptyList())
    val visitas: StateFlow<List<Visita>> = auth.sesion
        .flatMapLatest { s -> if (s == null) flowOf(emptyList()) else agenda.visitasDocente(s.usuarioId) }
        .estado(emptyList())
    val rutas: StateFlow<List<Ruta>> = combine(patrimonio.rutasOficiales(), patrimonio.rutasPersonales()) { a, b -> a + b }
        .estado(emptyList())

    var pestana by mutableStateOf(0)

    // ---- Formulario Planificar salida (CU-16) ----
    var nombre by mutableStateOf("")
    var fecha by mutableStateOf("")
    var grupo by mutableStateOf("")
    var objetivo by mutableStateOf("")
    var rutaSeleccionada by mutableStateOf<Ruta?>(null)
    var errores by mutableStateOf<Map<String, String>>(emptyMap())
        private set

    fun guardarSalida(onOk: () -> Unit) {
        val e = buildMap<String, String> {
            Validaciones.requerido(nombre, "El nombre")?.let { put("nombre", it) }
            if (fecha.isBlank()) put("fecha", "Seleccione la fecha")
            Validaciones.enteroEnRango(grupo, 1, 200, "El tamaño del grupo")?.let { put("grupo", it) }
        }
        errores = e
        if (e.isNotEmpty()) return
        ejecutar(onOk) { agenda.crearSalida(nombre.trim(), fecha, grupo.toInt(), objetivo.ifBlank { null }, rutaSeleccionada) }
    }
}
