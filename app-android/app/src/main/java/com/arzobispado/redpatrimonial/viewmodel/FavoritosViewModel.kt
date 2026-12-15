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

/** CU-14: lista de favoritos. */
class FavoritosViewModel(private val repo: FavoritoRepository) : BaseViewModel() {
    val favoritos: StateFlow<List<Favorito>> = repo.todos().estado(emptyList())
    var filtro by mutableStateOf<TipoFavorito?>(null)

    fun quitar(f: Favorito) {
        viewModelScope.launch { mensaje = repo.eliminar(f).mensaje }
    }
}
