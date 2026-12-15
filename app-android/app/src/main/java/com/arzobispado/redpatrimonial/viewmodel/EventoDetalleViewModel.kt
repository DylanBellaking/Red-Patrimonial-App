package com.arzobispado.redpatrimonial.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.arzobispado.redpatrimonial.data.repository.AuthRepository
import com.arzobispado.redpatrimonial.data.repository.FavoritoRepository
import com.arzobispado.redpatrimonial.data.repository.PatrimonioRepository
import com.arzobispado.redpatrimonial.model.*
import com.arzobispado.redpatrimonial.util.Coordenada
import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.util.GeoUtils
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class EventoDetalleViewModel(
    savedState: SavedStateHandle,
    repo: PatrimonioRepository,
    private val favoritos: FavoritoRepository
) : BaseViewModel() {
    private val eventoId: Long = checkNotNull(savedState.get<Long>("eventoId"))
    val evento: StateFlow<Evento?> = repo.evento(eventoId).estado(null)
    val esFavorito = favoritos.esFavorito(TipoFavorito.EVENTO, eventoId).estado(false)

    fun alternarFavorito(e: Evento) {
        viewModelScope.launch {
            val era = esFavorito.value
            mensaje = favoritos.alternar(TipoFavorito.EVENTO, e.id, e.titulo, Fechas.fechaHoraLegible(e.fechaHora), era).mensaje
        }
    }
}
