package com.arzobispado.redpatrimonial.data.repository

import com.arzobispado.redpatrimonial.data.local.AgendaDao
import com.arzobispado.redpatrimonial.data.local.UsuarioDao
import com.arzobispado.redpatrimonial.data.remote.*
import com.arzobispado.redpatrimonial.model.*
import com.arzobispado.redpatrimonial.util.Fechas
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import java.time.LocalDateTime
import kotlin.math.abs

/** Salidas pedagógicas, visitas y guías (CU-16 a CU-20, CU-27 a CU-31, CU-33). */
class AgendaRepository(
    private val dao: AgendaDao,
    private val usuarioDao: UsuarioDao,
    private val api: ApiService
) {
    companion object {
        const val HORAS_PLAZO_CAMBIO = 24L
        const val HORAS_BLOQUEO_GUIA = 2L
    }

    // ---------------- Lecturas ----------------
    fun salidas(): Flow<List<SalidaPedagogica>> = dao.observarSalidas()
    fun salida(id: Long): Flow<SalidaPedagogica?> = dao.observarSalida(id)
    fun visitasDocente(docenteId: Long): Flow<List<Visita>> = dao.observarVisitasDocente(docenteId)
    fun visitasRecinto(recintoId: Long): Flow<List<Visita>> = dao.observarVisitasRecinto(recintoId)
    fun visitasSalida(salidaId: Long): Flow<List<Visita>> = dao.observarVisitasSalida(salidaId)
    fun visita(id: Long): Flow<Visita?> = dao.observarVisita(id)
    fun guias(recintoId: Long): Flow<List<Guia>> = dao.observarGuias(recintoId)

    /** CU-30: recorridos asignados al guía con sesión iniciada. */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun recorridosGuia(usuarioId: Long): Flow<List<Visita>> = flow {
        val ids = dao.guiasDeUsuario(usuarioId).map { it.id }
        emitAll(dao.observarVisitasDeGuias(ids.ifEmpty { listOf(-1L) }))
    }

    /** Trae del servidor los datos del rol (si hay conexión). */
    suspend fun refrescar(sesion: Sesion) {
        when (sesion.rol) {
            Rol.DOCENTE -> {
                intentarRemoto { api.misSalidas() }?.let { dao.guardarSalidas(it) }
                intentarRemoto { api.misVisitas() }?.let { dao.guardarVisitas(it) }
            }
            Rol.ENCARGADO -> {
                intentarRemoto { api.solicitudesRecinto() }?.let { dao.guardarVisitas(it) }
                sesion.recintoId?.let { id -> intentarRemoto { api.guias(id) }?.let { dao.guardarGuias(it) } }
            }
            Rol.GUIA -> intentarRemoto { api.misRecorridos() }?.let { dao.guardarVisitas(it) }
            Rol.ADMIN -> intentarRemoto { api.usuarios() }?.let { l -> usuarioDao.guardar(l.map { it.aUsuario() }) }
            Rol.TURISTA -> Unit
        }
    }

    // ---------------- Docente (CU-16 a CU-20) ----------------

    suspend fun crearSalida(nombre: String, fecha: String, grupo: Int, objetivo: String?, ruta: Ruta?): Resultado =
        operar("Salida pedagógica guardada",
            remoto = { api.crearSalida(SalidaRequest(nombre, fecha, grupo, objetivo, ruta?.id)) },
            guardarRemoto = { dao.guardarSalidas(listOf(it)) },
            local = {
                dao.guardarSalidas(listOf(SalidaPedagogica(IdLocal.nuevo(), nombre, fecha, grupo, objetivo,
                    ruta?.id, ruta?.nombre, ruta?.duracionEstimadaMin, ruta?.advertencias ?: emptyList())))
            },
                idDe = { it.id })

    suspend fun solicitarVisita(
        sesion: Sesion, recinto: Recinto, fechaHora: String, grupo: Int, comentario: String?,
        requiereGuia: Boolean, salidaId: Long?
    ): Resultado =
        operar("Solicitud enviada: queda Pendiente",
            remoto = { api.solicitarVisita(VisitaRequest(recinto.id, fechaHora, grupo, comentario, requiereGuia, salidaId)) },
            guardarRemoto = { dao.guardarVisitas(listOf(it)) },
            local = {
                dao.guardarVisitas(listOf(Visita(
                    id = IdLocal.nuevo(), recintoId = recinto.id, recintoNombre = recinto.nombre,
                    docenteId = sesion.usuarioId, docenteNombre = sesion.nombre, institucion = sesion.institucion,
                    fechaHora = fechaHora, tamanoGrupo = grupo, comentario = comentario, requiereGuia = requiereGuia,
                    estadoAsignacion = if (requiereGuia) EstadoAsignacion.SOLICITADO else EstadoAsignacion.SIN_GUIA,
                    salidaId = salidaId, latitud = recinto.latitud, longitud = recinto.longitud)))
            },
                idDe = { it.id })

    private fun validarPlazo(v: Visita): String? {
        if (v.estado == EstadoVisita.CANCELADA || v.estado == EstadoVisita.RECHAZADA) return "La visita ya no está vigente"
        val fecha = Fechas.parseFechaHora(v.fechaHora) ?: return null
        return if (fecha.isBefore(LocalDateTime.now().plusHours(HORAS_PLAZO_CAMBIO)))
            "Los cambios deben hacerse con al menos $HORAS_PLAZO_CAMBIO horas de anticipación" else null
    }

    suspend fun modificarVisita(v: Visita, fechaHora: String, grupo: Int, comentario: String?, requiereGuia: Boolean): Resultado {
        validarPlazo(v)?.let { return Resultado.Error(it) }
        return operar("Visita modificada: vuelve a estado Pendiente",
            remoto = { api.modificarVisita(v.id, VisitaRequest(v.recintoId, fechaHora, grupo, comentario, requiereGuia, v.salidaId)) },
            guardarRemoto = { dao.guardarVisitas(listOf(it)) },
            local = {
                dao.guardarVisitas(listOf(v.copy(fechaHora = fechaHora, tamanoGrupo = grupo, comentario = comentario,
                    requiereGuia = requiereGuia, estado = EstadoVisita.PENDIENTE,
                    guiaId = if (requiereGuia) v.guiaId else null, guiaNombre = if (requiereGuia) v.guiaNombre else null,
                    estadoAsignacion = when {
                        !requiereGuia -> EstadoAsignacion.SIN_GUIA
                        v.guiaId == null -> EstadoAsignacion.SOLICITADO
                        else -> v.estadoAsignacion
                    })))
            })
    }

    suspend fun cancelarVisita(v: Visita): Resultado {
        validarPlazo(v)?.let { return Resultado.Error(it) }
        return operar("Visita cancelada",
            remoto = { api.cancelarVisita(v.id) },
            guardarRemoto = { dao.guardarVisitas(listOf(it)) },
            local = { dao.guardarVisitas(listOf(v.copy(estado = EstadoVisita.CANCELADA))) })
    }

    /** CU-18 / CU-29: guías activos, con horario y sin otra visita ±2 h. */
    suspend fun guiasDisponibles(recintoId: Long, fechaHora: String, visitaExcluida: Long? = null): List<Guia> {
        intentarRemoto { api.guiasDisponibles(recintoId, fechaHora) }?.let { return it }
        val fecha = Fechas.parseFechaHora(fechaHora) ?: return emptyList()
        return dao.guiasDeRecinto(recintoId).filter { g ->
            g.activo && !g.disponibilidad.isNullOrBlank() &&
                dao.visitasDeGuia(g.id).none { v ->
                    v.id != visitaExcluida && Fechas.parseFechaHora(v.fechaHora)?.let {
                        abs(java.time.Duration.between(it, fecha).toHours()) < HORAS_BLOQUEO_GUIA
                    } == true
                }
        }
    }

    // ---------------- Encargado (CU-27, CU-28, CU-29) ----------------

    suspend fun responderVisita(v: Visita, aceptar: Boolean, motivo: String?, nuevaFechaHora: String?): Resultado {
        if (!aceptar && nuevaFechaHora == null && motivo.isNullOrBlank()) {
            return Resultado.Error("Debe indicar el motivo del rechazo")
        }
        val mensaje = when {
            aceptar -> "Visita aceptada"
            nuevaFechaHora != null -> "Nuevo horario propuesto al docente"
            else -> "Visita rechazada"
        }
        return operar(mensaje,
            remoto = { api.responderVisita(v.id, RespuestaVisitaRequest(aceptar, motivo, nuevaFechaHora)) },
            guardarRemoto = { dao.guardarVisitas(listOf(it)) },
            local = {
                val actualizada = when {
                    aceptar -> v.copy(estado = EstadoVisita.ACEPTADA, motivoRechazo = null)
                    nuevaFechaHora != null -> v.copy(fechaHora = nuevaFechaHora,
                        motivoRechazo = "Horario propuesto por el encargado" + (motivo?.let { " — $it" } ?: ""))
                    else -> v.copy(estado = EstadoVisita.RECHAZADA, motivoRechazo = motivo)
                }
                dao.guardarVisitas(listOf(actualizada))
            })
    }

    suspend fun asignarGuia(v: Visita, g: Guia): Resultado =
        operar("Guía asignado: pendiente de confirmación",
            remoto = { api.asignarGuia(v.id, AsignarGuiaRequest(g.id)) },
            guardarRemoto = { dao.guardarVisitas(listOf(it)) },
            local = {
                dao.guardarVisitas(listOf(v.copy(guiaId = g.id, guiaNombre = g.nombre,
                    estadoAsignacion = EstadoAsignacion.PENDIENTE_CONFIRMACION)))
            })

    suspend fun guardarGuia(g: Guia): Resultado {
        // Regla CU-28: guía sin horario queda inactivo
        val guia = if (g.disponibilidad.isNullOrBlank()) g.copy(activo = false) else g
        val body = GuiaRequest(guia.nombre, guia.idiomas, guia.disponibilidad, guia.activo, guia.usuarioId)
        return if (guia.id == 0L) {
            operar("Guía registrado",
                remoto = { api.crearGuia(guia.recintoId, body) },
                guardarRemoto = { dao.guardarGuias(listOf(it)) },
                local = { dao.guardarGuias(listOf(guia.copy(id = IdLocal.nuevo()))) })
        } else {
            operar("Guía actualizado",
                remoto = { api.actualizarGuia(guia.recintoId, guia.id, body) },
                guardarRemoto = { dao.guardarGuias(listOf(it)) },
                local = { dao.guardarGuias(listOf(guia)) })
        }
    }

    suspend fun eliminarGuia(g: Guia): Resultado =
        operar("Guía eliminado",
            remoto = { api.eliminarGuia(g.recintoId, g.id) },
            guardarRemoto = { dao.eliminarGuia(g.id) },
            local = { dao.eliminarGuia(g.id) })

    // ---------------- Guía (CU-31) ----------------

    suspend fun confirmarRecorrido(v: Visita, confirmar: Boolean): Resultado =
        operar(if (confirmar) "Asignación confirmada" else "Asignación rechazada: se avisará al encargado",
            remoto = { api.confirmarRecorrido(v.id, ConfirmacionRequest(confirmar)) },
            guardarRemoto = { dao.guardarVisitas(listOf(it)) },
            local = {
                dao.guardarVisitas(listOf(
                    if (confirmar) v.copy(estadoAsignacion = EstadoAsignacion.CONFIRMADA)
                    else v.copy(estadoAsignacion = EstadoAsignacion.RECHAZADA, guiaId = null, guiaNombre = null)))
            })

    // ---------------- Admin (CU-33) ----------------

    fun usuarios(): Flow<List<Usuario>> = usuarioDao.observarTodos()

    suspend fun asignarRol(u: Usuario, rol: Rol, recinto: Recinto?): Resultado {
        if ((rol == Rol.ENCARGADO || rol == Rol.GUIA) && recinto == null) {
            return Resultado.Error("Encargado y Guía deben asociarse a un recinto")
        }
        val conRecinto = rol == Rol.ENCARGADO || rol == Rol.GUIA
        return operar("Rol actualizado",
            remoto = { api.asignarRol(u.id, AsignarRolRequest(rol, if (conRecinto) recinto?.id else null)) },
            guardarRemoto = { usuarioDao.guardar(listOf(it.aUsuario())) },
            local = {
                usuarioDao.guardar(listOf(u.copy(rol = rol,
                    recintoId = if (conRecinto) recinto?.id else null,
                    recintoNombre = if (conRecinto) recinto?.nombre else null)))
            })
    }
}
