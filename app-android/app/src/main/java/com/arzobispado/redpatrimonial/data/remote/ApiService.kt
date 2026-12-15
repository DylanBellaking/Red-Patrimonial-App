package com.arzobispado.redpatrimonial.data.remote

import com.arzobispado.redpatrimonial.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import retrofit2.http.*

/** Arma la parte "archivo" de una petición multipart con los bytes de la foto. */
fun parteImagen(bytes: ByteArray, tipoMime: String): MultipartBody.Part {
    val extension = when (tipoMime) { "image/png" -> "png"; "image/webp" -> "webp"; else -> "jpg" }
    return MultipartBody.Part.createFormData("archivo", "foto.$extension", bytes.toRequestBody(tipoMime.toMediaTypeOrNull()))
}

/** Endpoints del backend Spring Boot (ver backend/postman). */
interface ApiService {

    // ---------- Auth (CU-01 a CU-03) ----------
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("api/auth/register")
    suspend fun registrar(@Body body: RegisterRequest): AuthResponse

    @PUT("api/auth/me")
    suspend fun actualizarPerfil(@Body body: PerfilRequest): UsuarioDto

    /** Renueva el JWT al abrir la app con una sesión guardada en Room. */
    @POST("api/auth/refresh")
    suspend fun renovarToken(): AuthResponse

    // ---------- Favoritos (CU-14) y notificaciones (CU-15) ----------
    @GET("api/favoritos")
    suspend fun misFavoritos(): List<FavoritoDto>

    @POST("api/favoritos")
    suspend fun agregarFavorito(@Body body: FavoritoRequest): FavoritoDto

    @DELETE("api/favoritos/{tipo}/{refId}")
    suspend fun quitarFavorito(@Path("tipo") tipo: TipoFavorito, @Path("refId") refId: Long)

    @GET("api/notificaciones")
    suspend fun misNotificaciones(): List<Notificacion>

    @PATCH("api/notificaciones/leidas")
    suspend fun marcarNotificacionesLeidas(): Map<String, Int>

    // ---------- Imágenes (multipart) ----------
    @Multipart
    @POST("api/recintos/{id}/imagenes")
    suspend fun subirImagenRecinto(@Path("id") recintoId: Long, @Part archivo: MultipartBody.Part): Recinto

    @Multipart
    @POST("api/imagenes")
    suspend fun subirImagen(@Part archivo: MultipartBody.Part): ImagenSubida

    // ---------- Sincronización (CU-04) ----------
    @GET("api/sync")
    suspend fun sync(): SyncResponse

    // ---------- Recintos ----------
    @GET("api/recintos/{id}/bloques")
    suspend fun bloques(@Path("id") recintoId: Long): List<BloqueHorario>

    @POST("api/recintos")
    suspend fun crearRecinto(@Body body: RecintoRequest): Recinto

    @PUT("api/recintos/{id}")
    suspend fun actualizarRecinto(@Path("id") id: Long, @Body body: RecintoRequest): Recinto

    @PATCH("api/recintos/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Long, @Body body: EstadoRequest): Recinto

    @PATCH("api/recintos/{id}/activo")
    suspend fun cambiarActivo(@Path("id") id: Long, @Query("valor") valor: Boolean): Recinto

    @POST("api/recintos/{id}/bloques")
    suspend fun crearBloque(@Path("id") id: Long, @Body body: BloqueRequest): BloqueHorario

    @DELETE("api/recintos/{id}/bloques/{bloqueId}")
    suspend fun eliminarBloque(@Path("id") id: Long, @Path("bloqueId") bloqueId: Long)

    // ---------- Eventos y avisos ----------
    @POST("api/eventos")
    suspend fun crearEvento(@Body body: EventoRequest): Evento

    @PUT("api/eventos/{id}")
    suspend fun actualizarEvento(@Path("id") id: Long, @Body body: EventoRequest): Evento

    @DELETE("api/eventos/{id}")
    suspend fun eliminarEvento(@Path("id") id: Long)

    @PATCH("api/eventos/{id}/moderacion")
    suspend fun moderarEvento(@Path("id") id: Long, @Body body: ModeracionRequest): Evento

    @POST("api/avisos")
    suspend fun crearAviso(@Body body: AvisoRequest): Aviso

    @DELETE("api/avisos/{id}")
    suspend fun eliminarAviso(@Path("id") id: Long)

    @PATCH("api/avisos/{id}/moderacion")
    suspend fun moderarAviso(@Path("id") id: Long, @Body body: ModeracionRequest): Aviso

    @GET("api/encargado/publicaciones")
    suspend fun misPublicaciones(): MisPublicaciones

    @GET("api/admin/publicaciones")
    suspend fun publicacionesAdmin(): MisPublicaciones

    // ---------- Rutas ----------
    @GET("api/rutas/mias")
    suspend fun misRutas(): List<Ruta>

    @GET("api/rutas/admin")
    suspend fun rutasAdmin(): List<Ruta>

    @POST("api/rutas")
    suspend fun crearRuta(@Body body: RutaRequest): Ruta

    @PUT("api/rutas/{id}")
    suspend fun actualizarRuta(@Path("id") id: Long, @Body body: RutaRequest): Ruta

    @DELETE("api/rutas/{id}")
    suspend fun eliminarRuta(@Path("id") id: Long)

    // ---------- Docente ----------
    @GET("api/salidas")
    suspend fun misSalidas(): List<SalidaPedagogica>

    @POST("api/salidas")
    suspend fun crearSalida(@Body body: SalidaRequest): SalidaPedagogica

    @GET("api/visitas/mias")
    suspend fun misVisitas(): List<Visita>

    @POST("api/visitas")
    suspend fun solicitarVisita(@Body body: VisitaRequest): Visita

    @PUT("api/visitas/{id}")
    suspend fun modificarVisita(@Path("id") id: Long, @Body body: VisitaRequest): Visita

    @PATCH("api/visitas/{id}/cancelar")
    suspend fun cancelarVisita(@Path("id") id: Long): Visita

    @GET("api/recintos/{id}/guias/disponibles")
    suspend fun guiasDisponibles(@Path("id") recintoId: Long, @Query("fechaHora") fechaHora: String): List<Guia>

    // ---------- Encargado ----------
    @GET("api/visitas/recinto")
    suspend fun solicitudesRecinto(): List<Visita>

    @PATCH("api/visitas/{id}/respuesta")
    suspend fun responderVisita(@Path("id") id: Long, @Body body: RespuestaVisitaRequest): Visita

    @PATCH("api/visitas/{id}/guia")
    suspend fun asignarGuia(@Path("id") id: Long, @Body body: AsignarGuiaRequest): Visita

    @GET("api/recintos/{id}/guias")
    suspend fun guias(@Path("id") recintoId: Long): List<Guia>

    @POST("api/recintos/{id}/guias")
    suspend fun crearGuia(@Path("id") recintoId: Long, @Body body: GuiaRequest): Guia

    @PUT("api/recintos/{id}/guias/{guiaId}")
    suspend fun actualizarGuia(@Path("id") recintoId: Long, @Path("guiaId") guiaId: Long, @Body body: GuiaRequest): Guia

    @DELETE("api/recintos/{id}/guias/{guiaId}")
    suspend fun eliminarGuia(@Path("id") recintoId: Long, @Path("guiaId") guiaId: Long)

    // ---------- Guía ----------
    @GET("api/guia/recorridos")
    suspend fun misRecorridos(): List<Visita>

    @PATCH("api/guia/recorridos/{id}")
    suspend fun confirmarRecorrido(@Path("id") id: Long, @Body body: ConfirmacionRequest): Visita

    // ---------- Admin ----------
    @GET("api/admin/usuarios")
    suspend fun usuarios(): List<UsuarioDto>

    @PATCH("api/admin/usuarios/{id}/rol")
    suspend fun asignarRol(@Path("id") id: Long, @Body body: AsignarRolRequest): UsuarioDto
}
