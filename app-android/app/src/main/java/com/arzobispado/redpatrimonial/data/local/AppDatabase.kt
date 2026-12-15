package com.arzobispado.redpatrimonial.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.arzobispado.redpatrimonial.model.*

/**
 * Base de datos local Room. Guarda la copia de lo que entrega el backend y la sesión,
 * así la app abre rápido y muestra los últimos datos aunque el backend tarde en responder.
 * La fuente de verdad sigue siendo el backend (MySQL): toda creación o cambio pasa por la API.
 */
@Database(
    entities = [
        Recinto::class, BloqueHorario::class, Evento::class, Aviso::class,
        Ruta::class, ProgresoRuta::class, SalidaPedagogica::class, Visita::class, Guia::class,
        Usuario::class, Sesion::class, Favorito::class, Notificacion::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recintoDao(): RecintoDao
    abstract fun bloqueDao(): BloqueDao
    abstract fun eventoDao(): EventoDao
    abstract fun avisoDao(): AvisoDao
    abstract fun rutaDao(): RutaDao
    abstract fun agendaDao(): AgendaDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun favoritoDao(): FavoritoDao
    abstract fun notificacionDao(): NotificacionDao

    companion object {
        @Volatile
        private var instancia: AppDatabase? = null

        /** Una sola instancia para toda la app (singleton). */
        fun obtener(context: Context): AppDatabase = instancia ?: synchronized(this) {
            instancia ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "red_patrimonial.db")
                .fallbackToDestructiveMigration() // si cambia la versión, se vuelve a descargar del backend
                .build()
                .also { instancia = it }
        }
    }
}
