package com.arzobispado.redpatrimonial.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.arzobispado.redpatrimonial.data.repository.AuthRepository
import com.arzobispado.redpatrimonial.data.repository.FavoritoRepository
import com.arzobispado.redpatrimonial.data.repository.PatrimonioRepository
import com.arzobispado.redpatrimonial.model.*
import com.arzobispado.redpatrimonial.util.GeoUtils
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

/**
 * Trazar ruta personalizada (CU-12) o ruta oficial del Admin (CU-34).
 * Argumentos: oficial (Boolean), rutaId (Long, -1 = nueva), recintoId (Long, -1 = ninguno).
 */
class CrearRutaViewModel(
    savedState: SavedStateHandle,
    private val repo: PatrimonioRepository
) : BaseViewModel() {
    val oficial: Boolean = savedState.get<Boolean>("oficial") ?: false
    private val rutaIdEditar: Long = savedState.get<Long>("rutaId") ?: -1L
    private val recintoInicial: Long = savedState.get<Long>("recintoId") ?: -1L

    val recintos: StateFlow<List<Recinto>> = repo.recintos().estado(emptyList())

    val seleccionados = mutableStateListOf<Long>()
    var medio by mutableStateOf(MedioTraslado.A_PIE)
    var optimizar by mutableStateOf(true)
    var nombre by mutableStateOf("")
    var descripcion by mutableStateOf("")
    var publicada by mutableStateOf(true)
    var resultado by mutableStateOf<Ruta?>(null)
        private set
    var errorNombre by mutableStateOf<String?>(null)
        private set

    init {
        viewModelScope.launch {
            if (rutaIdEditar > 0) {
                repo.ruta(rutaIdEditar).firstOrNull()?.let { r ->
                    nombre = r.nombre
                    descripcion = r.descripcion ?: ""
                    medio = r.medio
                    publicada = r.publicada
                    seleccionados.addAll(r.paradas.map { it.recintoId })
                    optimizar = false
                    calcular()
                }
            } else if (recintoInicial > 0) {
                seleccionados.add(recintoInicial)
            }
        }
    }

    val esEdicion get() = rutaIdEditar > 0

    fun alternar(recintoId: Long) {
        if (recintoId in seleccionados) seleccionados.remove(recintoId) else seleccionados.add(recintoId)
        resultado = null
    }

    fun mover(indice: Int, delta: Int) {
        val destino = indice + delta
        if (destino !in seleccionados.indices) return
        val item = seleccionados.removeAt(indice)
        seleccionados.add(destino, item)
        optimizar = false
        resultado = null
    }

    /** Ordena paradas y calcula tiempos (en el teléfono, sin conexión ni GPS). */
    fun calcular() {
        viewModelScope.launch {
            if (seleccionados.size < 2) {
                mensaje = "Selecciona al menos 2 recintos"; return@launch
            }
            val lista = repo.recintosPorId(seleccionados.toList())
            val r = GeoUtils.calcularRuta(lista, medio, optimizar,
                nombre = nombre.ifBlank { "Mi ruta" }, oficial = oficial)
            resultado = r
            if (optimizar) {
                seleccionados.clear()
                seleccionados.addAll(r.paradas.map { it.recintoId })
            }
        }
    }

    fun guardar(onOk: () -> Unit) {
        val r = resultado ?: run { mensaje = "Primero calcula la ruta"; return }
        errorNombre = if (nombre.isBlank()) "Ponle un nombre a la ruta" else null
        if (errorNombre != null) return
        val aGuardar = r.copy(
            id = if (esEdicion) rutaIdEditar else 0L,
            nombre = nombre.trim(),
            descripcion = descripcion.ifBlank { null },
            oficial = oficial,
            publicada = publicada
        )
        ejecutar(onOk) { repo.guardarRuta(aGuardar, optimizar = false) }
    }
}
