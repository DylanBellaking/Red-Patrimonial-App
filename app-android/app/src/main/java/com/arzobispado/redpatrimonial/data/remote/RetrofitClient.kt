package com.arzobispado.redpatrimonial.data.remote

import com.google.gson.Gson
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Guarda el JWT en memoria para el interceptor (se carga desde la sesión al iniciar). */
object TokenHolder {
    @Volatile
    var token: String? = null
}

/**
 * Enlace principal con el backend (Retrofit 3.0.0 + Gson).
 * BASE_URL + la ruta de cada función de ApiService = URL completa,
 * ej: http://10.0.2.2:8080/ + api/eventos = http://10.0.2.2:8080/api/eventos
 */
object RetrofitClient {

    /**
     * 10.0.2.2 = el localhost del computador visto desde el emulador.
     * (Para el emulador "localhost" es el propio teléfono, por eso no sirve.)
     * En un teléfono físico usa la IP local del PC, ej: http://192.168.1.10:8080/
     */
    const val BASE_URL = "http://10.0.2.2:8080/"

    private val authInterceptor = Interceptor { chain ->
        val token = TokenHolder.token
        val request = if (!token.isNullOrBlank() && !token.startsWith("demo-")) {
            chain.request().newBuilder().addHeader("Authorization", "Bearer $token").build()
        } else chain.request()
        chain.proceed(request)
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        // Si el backend no responde en unos segundos, la app avisa el error
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS) // subida de fotos
        .build()

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}

/** Traduce excepciones de red a mensajes para el usuario. */
fun Throwable.mensajeUsuario(): String = when (this) {
    is HttpException -> {
        val cuerpo = response()?.errorBody()?.string()
        val api = runCatching { Gson().fromJson(cuerpo, ApiError::class.java) }.getOrNull()
        when {
            api?.campos?.isNotEmpty() == true -> api.campos.values.joinToString("\n")
            !api?.mensaje.isNullOrBlank() -> api!!.mensaje!!
            code() == 401 -> "Sesión expirada, vuelva a iniciar sesión"
            code() == 403 -> "No tiene permisos para esta acción"
            else -> "Error del servidor (${code()})"
        }
    }
    is IOException -> "No se pudo conectar con el servidor. Revisa que el backend esté corriendo en el puerto 8080"
    else -> message ?: "Error inesperado"
}

/** true si el error es de conexión (backend apagado / sin internet). */
fun Throwable.esSinConexion(): Boolean = this is IOException
