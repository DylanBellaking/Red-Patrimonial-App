package com.arzobispado.redpatrimonial.data.repository

import com.arzobispado.redpatrimonial.BuildConfig
import com.arzobispado.redpatrimonial.data.remote.TokenHolder
import com.arzobispado.redpatrimonial.data.remote.esSinConexion
import com.arzobispado.redpatrimonial.data.remote.mensajeUsuario
import kotlin.coroutines.cancellation.CancellationException

/** Resultado simple de una operación para mostrar en la UI (Snackbar). */
sealed interface Resultado {
    val mensaje: String
    data class Exito(override val mensaje: String) : Resultado
    data class Error(override val mensaje: String) : Resultado
}

/** IDs negativos para registros creados sin conexión (no chocan con los del servidor). */
object IdLocal {
    fun nuevo(): Long = -(System.currentTimeMillis() % 1_000_000_000L)
}

/** Sesión demo sin backend: solo existe si MODO_SIN_CONEXION = true en app/build.gradle.kts. */
fun enModoDemo(): Boolean = TokenHolder.token?.startsWith("demo-") == true

/**
 * Patrón usado en todos los repositorios (escrituras):
 * 1) llama a la API con Retrofit (POST/PUT/PATCH/DELETE): el backend lo guarda en MySQL;
 * 2) con la respuesta del backend actualiza la copia local en Room (la UI se refresca sola);
 * 3) si el backend responde un error de negocio o no hay conexión, se informa sin guardar nada.
 * Solo con MODO_SIN_CONEXION = true (demo sin servidor) se guarda únicamente en el teléfono.
 */
suspend fun <T> operar(
    mensajeOk: String,
    remoto: suspend () -> T,
    guardarRemoto: suspend (T) -> Unit,
    local: suspend () -> Unit,
    idDe: ((T) -> Long?)? = null
): Resultado {
    if (BuildConfig.MODO_SIN_CONEXION && enModoDemo()) {
        local()
        return Resultado.Exito("$mensajeOk (modo demo, guardado en el teléfono)")
    }
    return try {
        val respuesta = remoto()
        guardarRemoto(respuesta)
        // Muestra el ID que asignó MySQL, para comprobarlo en Workbench
        val id = idDe?.invoke(respuesta)
        Resultado.Exito(if (id != null) "$mensajeOk (ID $id)" else mensajeOk)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        if (e.esSinConexion() && BuildConfig.MODO_SIN_CONEXION) {
            local()
            Resultado.Exito("$mensajeOk (sin conexión: guardado en el teléfono)")
        } else {
            Resultado.Error(e.mensajeUsuario())
        }
    }
}

/** Lectura remota: si falla, se siguen mostrando los últimos datos guardados en Room. */
suspend fun <T> intentarRemoto(bloque: suspend () -> T): T? =
    if (enModoDemo()) null
    else try {
        bloque()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }
