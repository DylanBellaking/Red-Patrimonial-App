package com.arzobispado.redpatrimonial.data.remote

import com.arzobispado.redpatrimonial.model.*

// Cuerpos de petición/respuesta que no coinciden 1:1 con las clases del modelo.
// Los recintos, eventos, avisos, rutas, visitas y guías se reciben directo en las clases de model/.

data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(
    val nombre: String, val email: String, val password: String,
    val rol: Rol, val institucion: String?
)

data class UsuarioDto(
    val id: Long = 0, val nombre: String = "", val email: String = "", val rol: Rol = Rol.TURISTA,
    val institucion: String? = null, val recintoId: Long? = null, val recintoNombre: String? = null,
    val activo: Boolean = true, val notificaciones: Boolean = true
) {
    fun aUsuario() = Usuario(id, nombre, email, rol, institucion, recintoId, recintoNombre, activo)
}

data class AuthResponse(val token: String = "", val usuario: UsuarioDto = UsuarioDto())

data class PerfilRequest(val nombre: String, val institucion: String?, val notificaciones: Boolean? = null)

data class AsignarRolRequest(val rol: Rol, val recintoId: Long?)

data class RecintoRequest(
    val nombre: String, val tipo: TipoRecinto, val direccion: String, val comuna: String?,
    val latitud: Double, val longitud: Double, val descripcionHistorica: String?,
    val horarioRegular: String?, val imagenes: List<String>
)

data class EstadoRequest(val estado: EstadoRecinto)

data class BloqueRequest(val fecha: String, val horaInicio: String, val horaFin: String, val observacion: String?)

data class EventoRequest(
    val recintoId: Long?, val titulo: String, val tipo: TipoEvento, val fechaHora: String,
    val descripcion: String?, val imagenUrl: String?
)

data class AvisoRequest(val tipo: TipoAviso, val mensaje: String, val vigenteHasta: String)

data class ModeracionRequest(val oculto: Boolean)

data class RutaRequest(
    val nombre: String, val descripcion: String?, val medio: MedioTraslado,
    val recintoIds: List<Long>, val optimizar: Boolean, val publicada: Boolean?
)

data class SalidaRequest(
    val nombre: String, val fecha: String, val tamanoGrupo: Int, val objetivo: String?, val rutaId: Long?
)

data class VisitaRequest(
    val recintoId: Long, val fechaHora: String, val tamanoGrupo: Int, val comentario: String?,
    val requiereGuia: Boolean, val salidaId: Long?
)

data class RespuestaVisitaRequest(val aceptar: Boolean, val motivo: String?, val nuevaFechaHora: String?)

data class AsignarGuiaRequest(val guiaId: Long)

data class ConfirmacionRequest(val confirmar: Boolean)

data class GuiaRequest(
    val nombre: String, val idiomas: String?, val disponibilidad: String?, val activo: Boolean?, val usuarioId: Long?
)

data class MisPublicaciones(val eventos: List<Evento> = emptyList(), val avisos: List<Aviso> = emptyList())

data class SyncResponse(
    val recintos: List<Recinto> = emptyList(),
    val eventos: List<Evento> = emptyList(),
    val avisos: List<Aviso> = emptyList(),
    val rutas: List<Ruta> = emptyList(),
    val servidorEn: String? = null
)

/** Formato de error del backend (GlobalExceptionHandler). */
data class ApiError(val status: Int = 0, val mensaje: String? = null, val campos: Map<String, String>? = null)

// ---------- Favoritos (CU-14) y subida de imágenes ----------

data class FavoritoRequest(val tipo: TipoFavorito, val refId: Long, val titulo: String, val subtitulo: String?)

data class FavoritoDto(
    val id: Long = 0, val tipo: TipoFavorito = TipoFavorito.RECINTO, val refId: Long = 0,
    val titulo: String = "", val subtitulo: String? = null, val creadoEn: String? = null
) {
    fun aFavorito() = Favorito(tipo, refId, titulo, subtitulo,
        creadoEn = runCatching {
            java.time.LocalDateTime.parse(creadoEn).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        }.getOrDefault(System.currentTimeMillis()))
}

data class ImagenSubida(val url: String = "")
