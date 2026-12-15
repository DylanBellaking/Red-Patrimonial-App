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

/** Ficha patrimonial (CU-08, CU-09, CU-10, CU-14). Argumento de navegación: recintoId. */
class RecintoDetalleViewModel(
    savedState: SavedStateHandle,
    private val repo: PatrimonioRepository,
    private val favoritos: FavoritoRepository,
    auth: AuthRepository
) : BaseViewModel() {

    val recintoId: Long = checkNotNull(savedState.get<Long>("recintoId"))

    val sesion = auth.sesion.estado(null)
    val recinto: StateFlow<Recinto?> = repo.recinto(recintoId).estado(null)
    val bloques: StateFlow<List<BloqueHorario>> = repo.bloques(recintoId).estado(emptyList())
    val eventos: StateFlow<List<Evento>> = repo.eventosDeRecinto(recintoId).estado(emptyList())
    val avisos: StateFlow<List<Aviso>> = repo.avisosDeRecinto(recintoId).estado(emptyList())
    val esFavorito: StateFlow<Boolean> = favoritos.esFavorito(TipoFavorito.RECINTO, recintoId).estado(false)

    init {
        viewModelScope.launch { repo.refrescarBloques(recintoId) }
    }

    fun alternarFavorito(r: Recinto) {
        viewModelScope.launch {
            val era = esFavorito.value
            mensaje = favoritos.alternar(TipoFavorito.RECINTO, r.id, r.nombre, r.comuna, era).mensaje
        }
    }
}
