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

/** Formularios de login (CU-02) y registro (CU-01). */
class AuthViewModel(private val auth: AuthRepository) : BaseViewModel() {

    // ---- Login ----
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var errorEmail by mutableStateOf<String?>(null)
        private set
    var errorPassword by mutableStateOf<String?>(null)
        private set

    fun login(onOk: (Rol) -> Unit) {
        errorEmail = Validaciones.email(email)
        errorPassword = if (password.isBlank()) "Ingrese su contraseña" else null
        if (errorEmail != null || errorPassword != null) return
        conSesion(onOk) { auth.login(email, password) }
    }

    /** Ejecuta login/registro y, si resulta, entrega el rol para navegar a su inicio. */
    private fun conSesion(onOk: (Rol) -> Unit, accion: suspend () -> Resultado) {
        viewModelScope.launch {
            procesando = true
            val r = accion()
            procesando = false
            mensaje = r.mensaje
            if (r is Resultado.Exito) auth.sesion.first()?.let { onOk(it.rol) }
        }
    }

    /** Atajo para la demo: rellena las credenciales de una cuenta de prueba. */
    fun usarCuentaDemo(correo: String) {
        email = correo
        password = "Demo1234"
    }

    // ---- Registro ----
    var nombre by mutableStateOf("")
    var emailRegistro by mutableStateOf("")
    var passwordRegistro by mutableStateOf("")
    var confirmar by mutableStateOf("")
    var rol by mutableStateOf(Rol.TURISTA)
    var institucion by mutableStateOf("")
    var errores by mutableStateOf<Map<String, String>>(emptyMap())
        private set

    fun registrar(onOk: (Rol) -> Unit) {
        val e = buildMap<String, String> {
            Validaciones.requerido(nombre, "El nombre")?.let { put("nombre", it) }
            Validaciones.email(emailRegistro)?.let { put("email", it) }
            Validaciones.password(passwordRegistro)?.let { put("password", it) }
            if (confirmar != passwordRegistro) put("confirmar", "Las contraseñas no coinciden")
            if (rol == Rol.DOCENTE && institucion.isBlank()) put("institucion", "Indique su colegio o institución")
        }
        errores = e
        if (e.isNotEmpty()) return
        conSesion(onOk) {
            auth.registrar(nombre, emailRegistro, passwordRegistro, rol, institucion.ifBlank { null })
        }
    }
}
