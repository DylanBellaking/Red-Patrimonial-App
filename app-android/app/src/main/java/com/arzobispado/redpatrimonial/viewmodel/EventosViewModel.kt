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

/** Cartelera de eventos (CU-11). */
class EventosViewModel(repo: PatrimonioRepository) : BaseViewModel() {
    val eventos: StateFlow<List<Evento>> = repo.eventosProximos().estado(emptyList())

    var filtroTipo by mutableStateOf<TipoEvento?>(null)
    var soloEstaSemana by mutableStateOf(false)

    fun filtrar(lista: List<Evento>): List<Evento> {
        val limite = Fechas.iso(LocalDate.now().plusDays(7).atStartOfDay())
        return lista.filter { (filtroTipo == null || it.tipo == filtroTipo) && (!soloEstaSemana || it.fechaHora <= limite) }
    }
}
