package com.arzobispado.redpatrimonial.data.repository

import androidx.room.withTransaction
import com.arzobispado.redpatrimonial.BuildConfig
import com.arzobispado.redpatrimonial.data.local.AppDatabase
import com.arzobispado.redpatrimonial.data.local.SeedData
import com.arzobispado.redpatrimonial.data.remote.*
import com.arzobispado.redpatrimonial.model.*
import com.arzobispado.redpatrimonial.util.Fechas
import kotlinx.coroutines.flow.Flow
import java.time.LocalTime
import kotlin.coroutines.cancellation.CancellationException

/**
 * Recintos, horarios, eventos, avisos y rutas.
 * La UI observa los datos locales de Room (Flow) y este repositorio los llena con lo que
 * responde la API: cada creación o cambio va primero al backend (MySQL).
 */
class PatrimonioRepository(
    private val db: AppDatabase,
    private val api: ApiService
) {
    private val recintoDao = db.recintoDao()
    private val bloqueDao = db.bloqueDao()
    private val eventoDao = db.eventoDao()
    private val avisoDao = db.avisoDao()
    private val rutaDao = db.rutaDao()

    // ======================= Datos iniciales y sincronización (CU-04) =======================

    /** Solo en modo demo sin backend (MODO_SIN_CONEXION = true): carga datos de prueba en Room. */
    suspend fun inicializarSiVacio() {
        if (!BuildConfig.MODO_SIN_CONEXION || recintoDao.contar() > 0) return
        recintoDao.guardar(SeedData.recintos)
        bloqueDao.guardar(SeedData.bloques())
        eventoDao.guardar(SeedData.eventos())
        avisoDao.guardar(SeedData.avisos())
        rutaDao.guardar(SeedData.rutas())
        db.agendaDao().guardarGuias(SeedData.guias)
        db.agendaDao().guardarVisitas(SeedData.visitas())
        db.usuarioDao().guardar(SeedData.usuarios)
    }

    /**
     * CU-04: descarga recintos, eventos, avisos y rutas oficiales (GET api/sync) y reemplaza
     * la copia local de Room, así lo que se borró en el servidor también desaparece del teléfono.
     */
    suspend fun sincronizar(): Resultado {
        if (enModoDemo()) {
            return Resultado.Error("Modo demo: mostrando datos guardados en el teléfono")
        }
        return try {
            val s = api.sync()
            db.withTransaction {
                recintoDao.vaciar()
                recintoDao.guardar(s.recintos)
                eventoDao.vaciar()
                eventoDao.guardar(s.eventos)
                avisoDao.vaciar()
                avisoDao.guardar(s.avisos)
                rutaDao.vaciarOficiales()
                rutaDao.guardar(s.rutas)
            }
            Resultado.Exito("Datos actualizados desde el servidor")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resultado.Error(e.mensajeUsuario())
        }
    }

    /** CU-09 / CU-21: sube una foto de la galería al backend y la agrega a la galería del recinto. */
    suspend fun subirFotoRecinto(recintoId: Long, bytes: ByteArray, tipoMime: String): Resultado =
        operar("Foto subida al servidor",
            remoto = { api.subirImagenRecinto(recintoId, parteImagen(bytes, tipoMime)) },
            guardarRemoto = { recintoDao.guardar(it) },
            local = { })

    /** Sube la imagen de un evento y devuelve su URL (o null si falla) junto al mensaje. */
    suspend fun subirImagenEvento(bytes: ByteArray, tipoMime: String): Pair<String?, String> = try {
        val r = api.subirImagen(parteImagen(bytes, tipoMime))
        r.url to "Imagen subida al servidor"
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null to e.mensajeUsuario()
    }

    // ======================= Lecturas (Flow desde los datos locales) =======================

    fun recintos(): Flow<List<Recinto>> = recintoDao.observarActivos()
    fun todosLosRecintos(): Flow<List<Recinto>> = recintoDao.observarTodos()
    fun recinto(id: Long): Flow<Recinto?> = recintoDao.observar(id)
    suspend fun recintosPorId(ids: List<Long>): List<Recinto> {
        val mapa = recintoDao.obtenerVarios(ids).associateBy { it.id }
        return ids.mapNotNull { mapa[it] } // respeta el orden pedido
    }

    fun bloques(recintoId: Long): Flow<List<BloqueHorario>> = bloqueDao.observarDeRecinto(recintoId, Fechas.hoyIso())
    fun bloquesProximos(): Flow<List<BloqueHorario>> = bloqueDao.observarProximos(Fechas.hoyIso())

    suspend fun refrescarBloques(recintoId: Long) {
        intentarRemoto { api.bloques(recintoId) }?.let { bloqueDao.eliminarDeRecinto(recintoId); bloqueDao.guardar(it) }
    }

    fun eventosProximos(): Flow<List<Evento>> = eventoDao.observarProximos(Fechas.ahoraIso())
    fun eventosDeRecinto(recintoId: Long): Flow<List<Evento>> = eventoDao.observarDeRecinto(recintoId)
    fun todosLosEventos(): Flow<List<Evento>> = eventoDao.observarTodos()
    fun evento(id: Long): Flow<Evento?> = eventoDao.observar(id)

    fun avisosVigentes(): Flow<List<Aviso>> = avisoDao.observarVigentes(Fechas.ahoraIso())
    fun avisosDeRecinto(recintoId: Long): Flow<List<Aviso>> = avisoDao.observarDeRecinto(recintoId)
    fun todosLosAvisos(): Flow<List<Aviso>> = avisoDao.observarTodos()

    fun rutasOficiales(): Flow<List<Ruta>> = rutaDao.observarOficiales()
    fun rutasOficialesAdmin(): Flow<List<Ruta>> = rutaDao.observarOficialesAdmin()
    fun rutasPersonales(): Flow<List<Ruta>> = rutaDao.observarPersonales()
    fun ruta(id: Long): Flow<Ruta?> = rutaDao.observar(id)
    fun progreso(rutaId: Long): Flow<ProgresoRuta?> = rutaDao.observarProgreso(rutaId)

    // ======================= Encargado: recinto (CU-21, CU-22, CU-23) =======================

    suspend fun cambiarEstado(recinto: Recinto, estado: EstadoRecinto): Resultado =
        operar("Estado actualizado a ${estado.etiqueta}",
            remoto = { api.cambiarEstado(recinto.id, EstadoRequest(estado)) },
            guardarRemoto = { recintoDao.guardar(it) },
            local = { recintoDao.guardar(recinto.copy(estado = estado, actualizadoEn = Fechas.ahoraIso())) })

    /** Guarda la ficha: si id == 0 crea un recinto nuevo (Admin, CU-32). */
    suspend fun guardarRecinto(r: Recinto): Resultado {
        val body = RecintoRequest(r.nombre, r.tipo, r.direccion, r.comuna, r.latitud, r.longitud,
            r.descripcionHistorica, r.horarioRegular, r.imagenes)
        return if (r.id == 0L) {
            operar("Recinto creado",
                remoto = { api.crearRecinto(body) },
                guardarRemoto = { recintoDao.guardar(it) },
                local = { recintoDao.guardar(r.copy(id = IdLocal.nuevo(), actualizadoEn = Fechas.ahoraIso())) },
                idDe = { it.id })
        } else {
            operar("Ficha actualizada",
                remoto = { api.actualizarRecinto(r.id, body) },
                guardarRemoto = { recintoDao.guardar(it) },
                local = { recintoDao.guardar(r.copy(actualizadoEn = Fechas.ahoraIso())) })
        }
    }

    suspend fun cambiarActivo(r: Recinto, activo: Boolean): Resultado =
        operar(if (activo) "Recinto activado" else "Recinto desactivado",
            remoto = { api.cambiarActivo(r.id, activo) },
            guardarRemoto = { recintoDao.guardar(it) },
            local = { recintoDao.guardar(r.copy(activo = activo)) })

    suspend fun crearBloque(recintoId: Long, fecha: String, inicio: String, fin: String, obs: String?): Resultado {
        val hi = runCatching { LocalTime.parse(inicio) }.getOrNull()
        val hf = runCatching { LocalTime.parse(fin) }.getOrNull()
        if (hi == null || hf == null) return Resultado.Error("Horas no válidas")
        if (!hf.isAfter(hi)) return Resultado.Error("La hora de término debe ser posterior a la de inicio")
        // Flujo alternativo CU-23: bloque superpuesto
        val superpuesto = bloqueDao.delDia(recintoId, fecha).any {
            hi.isBefore(LocalTime.parse(it.horaFin)) && LocalTime.parse(it.horaInicio).isBefore(hf)
        }
        if (superpuesto) return Resultado.Error("El bloque se superpone con otro existente")
        return operar("Apertura especial publicada",
            remoto = { api.crearBloque(recintoId, BloqueRequest(fecha, inicio, fin, obs)) },
            guardarRemoto = { bloqueDao.guardar(listOf(it)) },
            local = { bloqueDao.guardar(listOf(BloqueHorario(IdLocal.nuevo(), recintoId, fecha, inicio, fin, obs))) },
                idDe = { it.id })
    }

    suspend fun eliminarBloque(b: BloqueHorario): Resultado =
        operar("Bloque eliminado",
            remoto = { api.eliminarBloque(b.recintoId, b.id) },
            guardarRemoto = { bloqueDao.eliminar(b.id) },
            local = { bloqueDao.eliminar(b.id) })

    // ======================= Eventos y avisos (CU-24, CU-25, CU-26, CU-35) =======================

    suspend fun guardarEvento(e: Evento): Resultado {
        val body = EventoRequest(e.recintoId, e.titulo, e.tipo, e.fechaHora, e.descripcion, e.imagenUrl)
        return if (e.id == 0L) {
            operar("Evento publicado",
                remoto = { api.crearEvento(body) },
                guardarRemoto = { eventoDao.guardar(listOf(it)) },
                local = { eventoDao.guardar(listOf(e.copy(id = IdLocal.nuevo()))) },
                idDe = { it.id })
        } else {
            operar("Evento actualizado",
                remoto = { api.actualizarEvento(e.id, body) },
                guardarRemoto = { eventoDao.guardar(listOf(it)) },
                local = { eventoDao.guardar(listOf(e)) })
        }
    }

    suspend fun eliminarEvento(e: Evento): Resultado =
        operar("Evento eliminado",
            remoto = { api.eliminarEvento(e.id) },
            guardarRemoto = { eventoDao.eliminar(e.id) },
            local = { eventoDao.eliminar(e.id) })

    suspend fun moderarEvento(e: Evento, oculto: Boolean): Resultado =
        operar(if (oculto) "Evento oculto" else "Evento visible",
            remoto = { api.moderarEvento(e.id, ModeracionRequest(oculto)) },
            guardarRemoto = { eventoDao.guardar(listOf(it)) },
            local = { eventoDao.guardar(listOf(e.copy(oculto = oculto))) })

    suspend fun crearAviso(recinto: Recinto, tipo: TipoAviso, mensaje: String, vigenteHasta: String): Resultado =
        operar("Aviso publicado en el mapa",
            remoto = { api.crearAviso(AvisoRequest(tipo, mensaje, vigenteHasta)) },
            guardarRemoto = { avisoDao.guardar(listOf(it)) },
            local = {
                avisoDao.guardar(listOf(Aviso(IdLocal.nuevo(), recinto.id, recinto.nombre, recinto.latitud,
                    recinto.longitud, tipo, mensaje, vigenteHasta, creadoEn = Fechas.ahoraIso())))
            },
                idDe = { it.id })

    suspend fun eliminarAviso(a: Aviso): Resultado =
        operar("Aviso eliminado",
            remoto = { api.eliminarAviso(a.id) },
            guardarRemoto = { avisoDao.eliminar(a.id) },
            local = { avisoDao.eliminar(a.id) })

    suspend fun moderarAviso(a: Aviso, oculto: Boolean): Resultado =
        operar(if (oculto) "Aviso oculto" else "Aviso visible",
            remoto = { api.moderarAviso(a.id, ModeracionRequest(oculto)) },
            guardarRemoto = { avisoDao.guardar(listOf(it)) },
            local = { avisoDao.guardar(listOf(a.copy(oculto = oculto))) })

    /** Encargado / Admin: trae publicaciones (incluye ocultas) del servidor. */
    suspend fun refrescarPublicaciones(esAdmin: Boolean) {
        intentarRemoto { if (esAdmin) api.publicacionesAdmin() else api.misPublicaciones() }?.let {
            eventoDao.guardar(it.eventos)
            avisoDao.guardar(it.avisos)
        }
    }

    // ======================= Rutas (CU-12, CU-13, CU-14, CU-34) =======================

    /** Guarda una ruta ya calculada. Si es oficial la publica el Admin. */
    suspend fun guardarRuta(ruta: Ruta, optimizar: Boolean): Resultado {
        val body = RutaRequest(ruta.nombre, ruta.descripcion, ruta.medio,
            ruta.paradas.map { it.recintoId }, optimizar, ruta.publicada)
        return if (ruta.id == 0L) {
            operar("Ruta guardada",
                remoto = { api.crearRuta(body) },
                guardarRemoto = { rutaDao.guardar(listOf(it)) },
                local = { rutaDao.guardar(listOf(ruta.copy(id = IdLocal.nuevo()))) },
                idDe = { it.id })
        } else {
            operar("Ruta actualizada",
                remoto = { api.actualizarRuta(ruta.id, body) },
                guardarRemoto = { rutaDao.guardar(listOf(it)) },
                local = { rutaDao.guardar(listOf(ruta)) })
        }
    }

    suspend fun eliminarRuta(ruta: Ruta): Resultado =
        operar("Ruta eliminada",
            remoto = { api.eliminarRuta(ruta.id) },
            guardarRemoto = { rutaDao.eliminar(ruta.id) },
            local = { rutaDao.eliminar(ruta.id) })

    suspend fun refrescarRutas(esAdmin: Boolean) {
        intentarRemoto { api.misRutas() }?.let { rutaDao.vaciarPersonales(); rutaDao.guardar(it) }
        if (esAdmin) intentarRemoto { api.rutasAdmin() }?.let { rutaDao.guardar(it) }
    }

    suspend fun guardarProgreso(progreso: ProgresoRuta) = rutaDao.guardarProgreso(progreso)
}
