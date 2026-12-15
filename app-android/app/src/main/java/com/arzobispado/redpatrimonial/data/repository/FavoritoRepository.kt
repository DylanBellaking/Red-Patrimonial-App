package com.arzobispado.redpatrimonial.data.repository

import com.arzobispado.redpatrimonial.data.local.FavoritoDao
import com.arzobispado.redpatrimonial.data.remote.ApiService
import com.arzobispado.redpatrimonial.data.remote.FavoritoRequest
import com.arzobispado.redpatrimonial.model.Favorito
import com.arzobispado.redpatrimonial.model.TipoFavorito
import kotlinx.coroutines.flow.Flow

/**
 * CU-14: favoritos de la cuenta. Se guardan en el backend (tabla "favoritos" de MySQL)
 * y se copian en Room. El backend los usa para avisar eventos y aperturas (CU-15).
 */
class FavoritoRepository(
    private val dao: FavoritoDao,
    private val api: ApiService
) {
    fun todos(): Flow<List<Favorito>> = dao.observarTodos()
    fun esFavorito(tipo: TipoFavorito, id: Long): Flow<Boolean> = dao.esFavorito(tipo.name, id)

    suspend fun alternar(tipo: TipoFavorito, id: Long, titulo: String, subtitulo: String?, actual: Boolean): Resultado =
        if (actual) {
            operar("Quitado de favoritos",
                remoto = { api.quitarFavorito(tipo, id) },
                guardarRemoto = { dao.eliminar(tipo.name, id) },
                local = { dao.eliminar(tipo.name, id) })
        } else {
            operar("Guardado en favoritos",
                remoto = { api.agregarFavorito(FavoritoRequest(tipo, id, titulo, subtitulo)) },
                guardarRemoto = { dao.guardar(it.aFavorito()) },
                local = { dao.guardar(Favorito(tipo, id, titulo, subtitulo)) })
        }

    suspend fun eliminar(f: Favorito): Resultado = alternar(f.tipo, f.refId, f.titulo, f.subtitulo, actual = true)

    /** Descarga los favoritos de la cuenta (al iniciar sesión o sincronizar). */
    suspend fun refrescar() {
        intentarRemoto { api.misFavoritos() }?.let { lista ->
            dao.vaciar()
            dao.guardarTodos(lista.map { it.aFavorito() })
        }
    }
}
