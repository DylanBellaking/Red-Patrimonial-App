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

/** Catálogo de rutas sugeridas (CU-13) y mis rutas (CU-14). */
class RutasViewModel(private val repo: PatrimonioRepository, auth: AuthRepository) : BaseViewModel() {
    val sesion = auth.sesion.estado(null)
    val oficiales: StateFlow<List<Ruta>> = repo.rutasOficiales().estado(emptyList())
    val personales: StateFlow<List<Ruta>> = repo.rutasPersonales().estado(emptyList())
    var pestana by mutableStateOf(0)

    fun eliminar(r: Ruta) = ejecutar { repo.eliminarRuta(r) }
}
