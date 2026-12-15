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

/** CU-30: recorridos del guía. */
class GuiaViewModel(auth: AuthRepository, agenda: AgendaRepository) : BaseViewModel() {
    val sesion = auth.sesion.estado(null)
    val recorridos: StateFlow<List<Visita>> = auth.sesion
        .flatMapLatest { s -> if (s == null) flowOf(emptyList()) else agenda.recorridosGuia(s.usuarioId) }
        .estado(emptyList())
}
