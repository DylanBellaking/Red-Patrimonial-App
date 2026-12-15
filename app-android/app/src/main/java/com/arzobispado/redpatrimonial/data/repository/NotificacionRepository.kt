package com.arzobispado.redpatrimonial.data.repository

import com.arzobispado.redpatrimonial.data.local.NotificacionDao
import com.arzobispado.redpatrimonial.data.remote.ApiService
import com.arzobispado.redpatrimonial.model.Notificacion
import kotlinx.coroutines.flow.Flow

/**
 * CU-15: notificaciones que el backend guarda para el usuario (tabla "notificaciones").
 * Se descargan al sincronizar y las nuevas se muestran como notificación del teléfono.
 */
class NotificacionRepository(
    private val dao: NotificacionDao,
    private val api: ApiService
) {
    fun todas(): Flow<List<Notificacion>> = dao.observarTodas()
    fun noLeidas(): Flow<Int> = dao.observarNoLeidas()

    /**
     * Descarga las notificaciones y devuelve las que todavía no se mostraron en el teléfono.
     * Las ya mostradas conservan esa marca para no repetir el aviso.
     */
    suspend fun refrescar(): List<Notificacion> {
        val remotas = intentarRemoto { api.misNotificaciones() } ?: return emptyList()
        val mostradas = dao.todas().filter { it.mostrada }.map { it.id }.toSet()
        val nuevas = remotas.filter { !it.leida && it.id !in mostradas }
        dao.vaciar()
        dao.guardar(remotas.map { it.copy(mostrada = it.id in mostradas || it.leida || it in nuevas) })
        return nuevas
    }

    /** Al abrir Novedades se marcan como leídas en el backend (PATCH api/notificaciones/leidas). */
    suspend fun marcarLeidas() {
        intentarRemoto { api.marcarNotificacionesLeidas() }?.let { dao.marcarTodasLeidas() }
    }
}
