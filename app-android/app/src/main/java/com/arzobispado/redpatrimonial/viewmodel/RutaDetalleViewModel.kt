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

/** Detalle y seguimiento de una ruta (CU-13): siguiente parada, marcar visitadas, progreso. */
class RutaDetalleViewModel(
    savedState: SavedStateHandle,
    private val repo: PatrimonioRepository,
    private val favoritos: FavoritoRepository
) : BaseViewModel() {
    val rutaId: Long = checkNotNull(savedState.get<Long>("rutaId"))
    val ruta: StateFlow<Ruta?> = repo.ruta(rutaId).estado(null)
    val progreso: StateFlow<ProgresoRuta?> = repo.progreso(rutaId).estado(null)
    val esFavorito = favoritos.esFavorito(TipoFavorito.RUTA, rutaId).estado(false)

    fun iniciar() = viewModelScope.launch {
        val actual = progreso.value
        repo.guardarProgreso(ProgresoRuta(rutaId, actual?.visitadas ?: emptyList(), enCurso = true))
    }

    fun reiniciar() = viewModelScope.launch {
        repo.guardarProgreso(ProgresoRuta(rutaId, emptyList(), enCurso = true))
    }

    fun marcarVisitada(recintoId: Long) = viewModelScope.launch {
        val r = ruta.value ?: return@launch
        val actual = progreso.value?.visitadas ?: emptyList()
        val nuevas = if (recintoId in actual) actual - recintoId else actual + recintoId
        val terminada = r.paradas.all { it.recintoId in nuevas }
        repo.guardarProgreso(ProgresoRuta(rutaId, nuevas, enCurso = !terminada))
        if (terminada) mensaje = "¡Ruta completada!"
    }

    /** Flujo alternativo CU-13: abandonar guarda el progreso. */
    fun abandonar() = viewModelScope.launch {
        val actual = progreso.value ?: return@launch
        repo.guardarProgreso(actual.copy(enCurso = false))
        mensaje = "Progreso guardado. Puedes retomar la ruta cuando quieras."
    }

    /** Siguiente parada pendiente y minutos estimados desde la parada anterior. */
    fun siguienteParada(r: Ruta, visitadas: List<Long>): Pair<Parada, Int>? {
        val sig = r.paradas.firstOrNull { it.recintoId !in visitadas } ?: return null
        return sig to sig.minutosDesdeAnterior
    }

    fun alternarFavorito(r: Ruta) = viewModelScope.launch {
        val era = esFavorito.value
        mensaje = favoritos.alternar(TipoFavorito.RUTA, r.id, r.nombre, GeoUtils.formatearDuracion(r.duracionEstimadaMin), era).mensaje
    }
}
