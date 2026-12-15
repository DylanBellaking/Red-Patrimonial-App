package com.arzobispado.redpatrimonial.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arzobispado.redpatrimonial.data.repository.Resultado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Comportamiento común: mensaje para Snackbar, indicador de carga y helper de Flow. */
abstract class BaseViewModel : ViewModel() {

    var mensaje by mutableStateOf<String?>(null)
        protected set

    var procesando by mutableStateOf(false)
        protected set

    fun mensajeMostrado() {
        mensaje = null
    }

    /** Ejecuta una operación del repositorio y publica su mensaje. */
    protected fun ejecutar(onExito: () -> Unit = {}, accion: suspend () -> Resultado) {
        viewModelScope.launch {
            procesando = true
            val r = accion()
            procesando = false
            mensaje = r.mensaje
            if (r is Resultado.Exito) onExito()
        }
    }

    protected fun <T> Flow<T>.estado(inicial: T): StateFlow<T> =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), inicial)
}
