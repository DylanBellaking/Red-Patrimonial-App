package com.arzobispado.redpatrimonial.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.arzobispado.redpatrimonial.data.repository.AgendaRepository
import com.arzobispado.redpatrimonial.data.repository.AuthRepository
import com.arzobispado.redpatrimonial.data.repository.FavoritoRepository
import com.arzobispado.redpatrimonial.data.repository.NotificacionRepository
import com.arzobispado.redpatrimonial.data.repository.PatrimonioRepository
import com.arzobispado.redpatrimonial.data.repository.Resultado
import com.arzobispado.redpatrimonial.model.Rol
import com.arzobispado.redpatrimonial.model.Sesion
import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.util.Notificador
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Sesión global de la app + sincronización (CU-02, CU-04, CU-15). Vive a nivel de la Activity. */
class SesionViewModel(
    private val auth: AuthRepository,
    private val patrimonio: PatrimonioRepository,
    private val agenda: AgendaRepository,
    private val favoritos: FavoritoRepository,
    private val notificaciones: NotificacionRepository,
    private val notificador: Notificador
) : BaseViewModel() {

    val sesion: StateFlow<Sesion?> = auth.sesion.estado(null)

    /** false mientras se revisa la sesión guardada en Room (pantalla Splash). */
    var listo by mutableStateOf(false)
        private set

    /** Rol de la sesión guardada al abrir la app (null = ir al login). */
    var rolInicial by mutableStateOf<Rol?>(null)
        private set

    var sincronizando by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            patrimonio.inicializarSiVacio() // solo en modo demo sin backend
            val guardada = auth.cargarToken()
            // La sesión queda en Room: al volver a la app se renueva el token en el backend
            rolInicial = if (guardada != null && !auth.renovarSesion()) {
                auth.cerrarSesion()
                null
            } else guardada?.rol
            listo = true
            sincronizar(silencioso = true)
        }
    }

    /** CU-04: trae del backend el catálogo y los datos de la cuenta, y los guarda en Room. */
    fun sincronizar(silencioso: Boolean = false) {
        viewModelScope.launch {
            sincronizando = true
            val r = patrimonio.sincronizar()
            auth.sesion.first()?.let { s ->
                agenda.refrescar(s)
                patrimonio.refrescarRutas(s.rol == Rol.ADMIN)
                if (s.rol == Rol.ENCARGADO || s.rol == Rol.ADMIN) patrimonio.refrescarPublicaciones(s.rol == Rol.ADMIN)
                favoritos.refrescar()
                // CU-15: las notificaciones nuevas se muestran en la barra del teléfono
                val nuevas = notificaciones.refrescar()
                if (s.notificaciones) notificador.mostrar(nuevas)
                if (r is Resultado.Exito) auth.marcarSincronizacion(Fechas.ahoraIso())
            }
            sincronizando = false
            if (!silencioso) mensaje = r.mensaje
        }
    }

    fun cerrarSesion(onOk: () -> Unit) {
        viewModelScope.launch {
            auth.cerrarSesion()
            onOk()
            sincronizar(silencioso = true) // vuelve a cargar el catálogo público
        }
    }
}
