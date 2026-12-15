package com.arzobispado.redpatrimonial.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.arzobispado.redpatrimonial.data.repository.AgendaRepository
import com.arzobispado.redpatrimonial.data.repository.AuthRepository
import com.arzobispado.redpatrimonial.data.repository.PatrimonioRepository
import com.arzobispado.redpatrimonial.data.repository.Resultado
import com.arzobispado.redpatrimonial.model.Rol
import com.arzobispado.redpatrimonial.model.Sesion
import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.util.Validaciones
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** CU-03: editar perfil y preferencias. */
class PerfilViewModel(private val auth: AuthRepository) : BaseViewModel() {
    val sesion = auth.sesion.estado(null)

    var nombre by mutableStateOf("")
    var institucion by mutableStateOf("")
    var notificaciones by mutableStateOf(true)
    var editando by mutableStateOf(false)

    fun empezarEdicion(s: Sesion) {
        nombre = s.nombre
        institucion = s.institucion ?: ""
        notificaciones = s.notificaciones
        editando = true
    }

    fun guardar() {
        if (nombre.isBlank()) {
            mensaje = "El nombre es obligatorio"; return
        }
        ejecutar({ editando = false }) { auth.actualizarPerfil(nombre, institucion.ifBlank { null }, notificaciones) }
    }

    fun cambiarNotificaciones(s: Sesion, activar: Boolean) {
        ejecutar { auth.actualizarPerfil(s.nombre, s.institucion, activar) }
    }
}
