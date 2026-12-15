package com.arzobispado.redpatrimonial.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.arzobispado.redpatrimonial.data.repository.AuthRepository
import com.arzobispado.redpatrimonial.data.repository.FavoritoRepository
import com.arzobispado.redpatrimonial.data.repository.NotificacionRepository
import com.arzobispado.redpatrimonial.data.repository.PatrimonioRepository
import com.arzobispado.redpatrimonial.model.*
import com.arzobispado.redpatrimonial.util.Coordenada
import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.util.GeoUtils
import com.arzobispado.redpatrimonial.util.Ubicacion
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Mapa, cercanos, búsqueda y novedades (CU-05, CU-06, CU-07, CU-15). */
class ExplorarViewModel(
    private val repo: PatrimonioRepository,
    auth: AuthRepository,
    private val notificacionesRepo: NotificacionRepository
) : BaseViewModel() {

    val sesion: StateFlow<Sesion?> = auth.sesion.estado(null)
    val recintos: StateFlow<List<Recinto>> = repo.recintos().estado(emptyList())
    val avisos: StateFlow<List<Aviso>> = repo.avisosVigentes().estado(emptyList())
    val eventos: StateFlow<List<Evento>> = repo.eventosProximos().estado(emptyList())
    val bloques: StateFlow<List<BloqueHorario>> = repo.bloquesProximos().estado(emptyList())

    /** CU-15: notificaciones de la cuenta que entregó el backend. */
    val notificaciones: StateFlow<List<Notificacion>> = notificacionesRepo.todas().estado(emptyList())
    val noLeidas: StateFlow<Int> = notificacionesRepo.noLeidas().estado(0)

    /** Al abrir Novedades: trae las notificaciones y las marca como leídas en el backend. */
    fun abrirNovedades() {
        viewModelScope.launch {
            notificacionesRepo.refrescar()
            notificacionesRepo.marcarLeidas()
        }
    }

    // ---- Filtros (CU-07) ----
    var busqueda by mutableStateOf("")
    var filtroTipo by mutableStateOf<TipoRecinto?>(null)
    var filtroEstado by mutableStateOf<EstadoRecinto?>(null)
    var mostrarEventosEnMapa by mutableStateOf(true)

    fun filtrar(lista: List<Recinto>): List<Recinto> {
        val q = busqueda.trim().lowercase()
        return lista.filter { r ->
            (q.isEmpty() || r.nombre.lowercase().contains(q) || (r.comuna?.lowercase()?.contains(q) == true)) &&
                (filtroTipo == null || r.tipo == filtroTipo) &&
                (filtroEstado == null || r.estado == filtroEstado)
        }
    }

    fun limpiarFiltros() {
        busqueda = ""; filtroTipo = null; filtroEstado = null
    }

    // ---- Punto de referencia (CU-05, CU-06) ----
    // Recurso del teléfono: GPS. Si no hay permiso, no hay señal o la posición está fuera
    // de Santiago (ej: el emulador parte en EE.UU.), se usa Plaza de Armas, centro de la red.
    var radioKm by mutableStateOf(3.0)

    /** Posición del GPS del teléfono (null = sin permiso o sin señal). */
    var ubicacionGps by mutableStateOf<Coordenada?>(null)

    private val plazaDeArmas = Coordenada(GeoUtils.PLAZA_ARMAS_LAT, GeoUtils.PLAZA_ARMAS_LNG)

    /** true si las distancias se están midiendo desde el GPS del teléfono. */
    val usandoGps: Boolean
        get() = ubicacionGps?.let {
            GeoUtils.distanciaKm(it.lat, it.lng, plazaDeArmas.lat, plazaDeArmas.lng) <= Ubicacion.MAX_KM_DESDE_SANTIAGO
        } ?: false

    /** Texto para la pantalla: desde dónde se miden las distancias. */
    val origenDistancias: String
        get() = when {
            usandoGps -> "tu ubicación (GPS)"
            ubicacionGps != null -> "Plaza de Armas (tu GPS está fuera de Santiago)"
            else -> "Plaza de Armas"
        }

    /** Centro del mapa y punto de referencia para "Cerca de". */
    fun centro(): Coordenada = if (usandoGps) ubicacionGps!! else plazaDeArmas

    /** CU-06: recintos dentro del radio, ordenados por distancia. */
    fun cercanos(lista: List<Recinto>): List<Pair<Recinto, Double>> {
        val c = centro()
        return lista.map { it to GeoUtils.distanciaKm(c.lat, c.lng, it.latitud, it.longitud) }
            .filter { it.second <= radioKm }
            .sortedBy { it.second }
    }

    /** CU-15: novedades = avisos, aperturas especiales y eventos de los próximos 7 días. */
    fun eventosSemana(lista: List<Evento>): List<Evento> {
        val limite = Fechas.iso(LocalDate.now().plusDays(7).atStartOfDay())
        return lista.filter { it.fechaHora <= limite }
    }

    fun sincronizar() {
        viewModelScope.launch { mensaje = repo.sincronizar().mensaje }
    }
}
