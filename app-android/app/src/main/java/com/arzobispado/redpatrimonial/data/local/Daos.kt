package com.arzobispado.redpatrimonial.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.arzobispado.redpatrimonial.model.*
import kotlinx.coroutines.flow.Flow

/*
 * DAO de Room (base local "red_patrimonial.db").
 * Room guarda la copia de lo que entrega el backend: la UI observa estos Flow y se actualiza sola
 * cada vez que un repositorio guarda la respuesta de la API.
 * Las fechas son texto ISO (2026-12-01T19:00:00), así se pueden comparar con >= y <.
 */

@Dao
interface RecintoDao {
    @Query("SELECT * FROM recintos WHERE activo = 1 ORDER BY nombre")
    fun observarActivos(): Flow<List<Recinto>>

    @Query("SELECT * FROM recintos ORDER BY nombre")
    fun observarTodos(): Flow<List<Recinto>>

    @Query("SELECT * FROM recintos WHERE id = :id")
    fun observar(id: Long): Flow<Recinto?>

    @Query("SELECT * FROM recintos WHERE id = :id")
    suspend fun obtener(id: Long): Recinto?

    @Query("SELECT * FROM recintos WHERE id IN (:ids)")
    suspend fun obtenerVarios(ids: List<Long>): List<Recinto>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(recintos: List<Recinto>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(recinto: Recinto)

    @Query("SELECT COUNT(*) FROM recintos")
    suspend fun contar(): Int

    @Query("DELETE FROM recintos")
    suspend fun vaciar()
}

@Dao
interface BloqueDao {
    @Query("SELECT * FROM bloques WHERE recintoId = :recintoId AND fecha >= :desde ORDER BY fecha, horaInicio")
    fun observarDeRecinto(recintoId: Long, desde: String): Flow<List<BloqueHorario>>

    @Query("SELECT * FROM bloques WHERE fecha >= :desde ORDER BY fecha, horaInicio")
    fun observarProximos(desde: String): Flow<List<BloqueHorario>>

    @Query("SELECT * FROM bloques WHERE recintoId = :recintoId AND fecha = :fecha")
    suspend fun delDia(recintoId: Long, fecha: String): List<BloqueHorario>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(bloques: List<BloqueHorario>)

    @Query("DELETE FROM bloques WHERE id = :id")
    suspend fun eliminar(id: Long)

    @Query("DELETE FROM bloques WHERE recintoId = :recintoId")
    suspend fun eliminarDeRecinto(recintoId: Long)
}

@Dao
interface EventoDao {
    @Query("SELECT * FROM eventos WHERE oculto = 0 AND fechaHora >= :desde ORDER BY fechaHora")
    fun observarProximos(desde: String): Flow<List<Evento>>

    @Query("SELECT * FROM eventos WHERE recintoId = :recintoId ORDER BY fechaHora DESC")
    fun observarDeRecinto(recintoId: Long): Flow<List<Evento>>

    @Query("SELECT * FROM eventos ORDER BY fechaHora DESC")
    fun observarTodos(): Flow<List<Evento>>

    @Query("SELECT * FROM eventos WHERE id = :id")
    fun observar(id: Long): Flow<Evento?>

    @Query("SELECT * FROM eventos WHERE id = :id")
    suspend fun obtener(id: Long): Evento?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(eventos: List<Evento>)

    @Query("DELETE FROM eventos WHERE id = :id")
    suspend fun eliminar(id: Long)

    @Query("DELETE FROM eventos")
    suspend fun vaciar()
}

@Dao
interface AvisoDao {
    @Query("SELECT * FROM avisos WHERE oculto = 0 AND vigenteHasta > :ahora ORDER BY creadoEn DESC")
    fun observarVigentes(ahora: String): Flow<List<Aviso>>

    @Query("SELECT * FROM avisos WHERE recintoId = :recintoId ORDER BY creadoEn DESC")
    fun observarDeRecinto(recintoId: Long): Flow<List<Aviso>>

    @Query("SELECT * FROM avisos ORDER BY creadoEn DESC")
    fun observarTodos(): Flow<List<Aviso>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(avisos: List<Aviso>)

    @Query("DELETE FROM avisos WHERE id = :id")
    suspend fun eliminar(id: Long)

    @Query("DELETE FROM avisos")
    suspend fun vaciar()
}

@Dao
interface RutaDao {
    @Query("SELECT * FROM rutas WHERE oficial = 1 AND publicada = 1 ORDER BY nombre")
    fun observarOficiales(): Flow<List<Ruta>>

    @Query("SELECT * FROM rutas WHERE oficial = 1 ORDER BY nombre")
    fun observarOficialesAdmin(): Flow<List<Ruta>>

    @Query("SELECT * FROM rutas WHERE oficial = 0 ORDER BY id DESC")
    fun observarPersonales(): Flow<List<Ruta>>

    @Query("SELECT * FROM rutas WHERE id = :id")
    fun observar(id: Long): Flow<Ruta?>

    @Query("SELECT * FROM rutas WHERE id = :id")
    suspend fun obtener(id: Long): Ruta?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(rutas: List<Ruta>)

    @Query("DELETE FROM rutas WHERE id = :id")
    suspend fun eliminar(id: Long)

    @Query("DELETE FROM rutas WHERE oficial = 1")
    suspend fun vaciarOficiales()

    @Query("DELETE FROM rutas WHERE oficial = 0")
    suspend fun vaciarPersonales()

    // Progreso al seguir una ruta (CU-13): es propio del teléfono
    @Query("SELECT * FROM progreso_rutas WHERE rutaId = :rutaId")
    fun observarProgreso(rutaId: Long): Flow<ProgresoRuta?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarProgreso(progreso: ProgresoRuta)
}

@Dao
interface AgendaDao {
    // ---- Salidas ----
    @Query("SELECT * FROM salidas ORDER BY fecha DESC")
    fun observarSalidas(): Flow<List<SalidaPedagogica>>

    @Query("SELECT * FROM salidas WHERE id = :id")
    fun observarSalida(id: Long): Flow<SalidaPedagogica?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarSalidas(lista: List<SalidaPedagogica>)

    // ---- Visitas ----
    @Query("SELECT * FROM visitas WHERE docenteId = :docenteId ORDER BY fechaHora DESC")
    fun observarVisitasDocente(docenteId: Long): Flow<List<Visita>>

    @Query("SELECT * FROM visitas WHERE recintoId = :recintoId ORDER BY fechaHora")
    fun observarVisitasRecinto(recintoId: Long): Flow<List<Visita>>

    @Query("SELECT * FROM visitas WHERE guiaId IN (:guiaIds) AND estado != 'CANCELADA' ORDER BY fechaHora")
    fun observarVisitasDeGuias(guiaIds: List<Long>): Flow<List<Visita>>

    @Query("SELECT * FROM visitas WHERE salidaId = :salidaId ORDER BY fechaHora")
    fun observarVisitasSalida(salidaId: Long): Flow<List<Visita>>

    @Query("SELECT * FROM visitas WHERE id = :id")
    fun observarVisita(id: Long): Flow<Visita?>

    @Query("SELECT * FROM visitas WHERE id = :id")
    suspend fun obtenerVisita(id: Long): Visita?

    @Query("SELECT * FROM visitas WHERE guiaId = :guiaId AND estado != 'CANCELADA' AND estadoAsignacion != 'RECHAZADA'")
    suspend fun visitasDeGuia(guiaId: Long): List<Visita>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarVisitas(lista: List<Visita>)

    // ---- Guías ----
    @Query("SELECT * FROM guias WHERE recintoId = :recintoId ORDER BY nombre")
    fun observarGuias(recintoId: Long): Flow<List<Guia>>

    @Query("SELECT * FROM guias WHERE recintoId = :recintoId ORDER BY nombre")
    suspend fun guiasDeRecinto(recintoId: Long): List<Guia>

    @Query("SELECT * FROM guias WHERE id = :id")
    suspend fun obtenerGuia(id: Long): Guia?

    @Query("SELECT * FROM guias WHERE usuarioId = :usuarioId")
    suspend fun guiasDeUsuario(usuarioId: Long): List<Guia>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarGuias(lista: List<Guia>)

    @Query("DELETE FROM guias WHERE id = :id")
    suspend fun eliminarGuia(id: Long)
}

@Dao
interface UsuarioDao {
    @Query("""
        SELECT * FROM usuarios ORDER BY
        CASE rol WHEN 'TURISTA' THEN 0 WHEN 'DOCENTE' THEN 1 WHEN 'ENCARGADO' THEN 2
                 WHEN 'GUIA' THEN 3 ELSE 4 END, nombre
    """)
    fun observarTodos(): Flow<List<Usuario>>

    @Query("SELECT * FROM usuarios WHERE email = :email COLLATE NOCASE LIMIT 1")
    suspend fun porEmail(email: String): Usuario?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(lista: List<Usuario>)

    // ---- Sesión (una sola fila con id = 1; queda guardada al cerrar la app) ----
    @Query("SELECT * FROM sesion WHERE id = 1")
    fun observarSesion(): Flow<Sesion?>

    @Query("SELECT * FROM sesion WHERE id = 1")
    suspend fun sesion(): Sesion?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarSesion(sesion: Sesion)

    @Query("DELETE FROM sesion")
    suspend fun cerrarSesion()
}

@Dao
interface FavoritoDao {
    @Query("SELECT * FROM favoritos ORDER BY creadoEn DESC")
    fun observarTodos(): Flow<List<Favorito>>

    @Query("SELECT EXISTS(SELECT 1 FROM favoritos WHERE tipo = :tipo AND refId = :refId)")
    fun esFavorito(tipo: String, refId: Long): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(favorito: Favorito)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodos(favoritos: List<Favorito>)

    @Delete
    suspend fun eliminar(favorito: Favorito)

    @Query("DELETE FROM favoritos WHERE tipo = :tipo AND refId = :refId")
    suspend fun eliminar(tipo: String, refId: Long)

    @Query("DELETE FROM favoritos")
    suspend fun vaciar()
}

@Dao
interface NotificacionDao {
    @Query("SELECT * FROM notificaciones ORDER BY creadoEn DESC")
    fun observarTodas(): Flow<List<Notificacion>>

    @Query("SELECT COUNT(*) FROM notificaciones WHERE leida = 0")
    fun observarNoLeidas(): Flow<Int>

    @Query("SELECT * FROM notificaciones")
    suspend fun todas(): List<Notificacion>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(lista: List<Notificacion>)

    @Query("UPDATE notificaciones SET leida = 1")
    suspend fun marcarTodasLeidas()

    @Query("DELETE FROM notificaciones")
    suspend fun vaciar()
}
