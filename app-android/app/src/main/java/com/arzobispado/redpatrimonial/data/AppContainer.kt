package com.arzobispado.redpatrimonial.data

import android.content.Context
import com.arzobispado.redpatrimonial.data.local.AppDatabase
import com.arzobispado.redpatrimonial.data.remote.RetrofitClient
import com.arzobispado.redpatrimonial.data.repository.AgendaRepository
import com.arzobispado.redpatrimonial.data.repository.AuthRepository
import com.arzobispado.redpatrimonial.data.repository.FavoritoRepository
import com.arzobispado.redpatrimonial.data.repository.NotificacionRepository
import com.arzobispado.redpatrimonial.data.repository.PatrimonioRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Inyección de dependencias manual: un solo lugar donde se crean los repositorios.
 * Cada repositorio recibe la API (Retrofit → backend → MySQL) y los DAO de Room (copia local).
 */
class AppContainer(context: Context) {
    private val db = AppDatabase.obtener(context)
    private val api = RetrofitClient.api

    val authRepository = AuthRepository(api, db.usuarioDao(),
        limpiarDatosLocales = { withContext(Dispatchers.IO) { db.clearAllTables() } })
    val patrimonioRepository = PatrimonioRepository(db, api)
    val agendaRepository = AgendaRepository(db.agendaDao(), db.usuarioDao(), api)
    val favoritoRepository = FavoritoRepository(db.favoritoDao(), api)
    val notificacionRepository = NotificacionRepository(db.notificacionDao(), api)
}
