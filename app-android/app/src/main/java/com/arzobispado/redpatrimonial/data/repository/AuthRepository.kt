package com.arzobispado.redpatrimonial.data.repository

import com.arzobispado.redpatrimonial.BuildConfig
import com.arzobispado.redpatrimonial.data.local.SeedData
import com.arzobispado.redpatrimonial.data.local.UsuarioDao
import com.arzobispado.redpatrimonial.data.remote.*
import com.arzobispado.redpatrimonial.model.Rol
import com.arzobispado.redpatrimonial.model.Sesion
import com.arzobispado.redpatrimonial.model.Usuario
import kotlinx.coroutines.flow.Flow
import kotlin.coroutines.cancellation.CancellationException

/** CU-01 Registro, CU-02 Login por rol, CU-03 Perfil y cierre de sesión. */
class AuthRepository(
    private val api: ApiService,
    private val usuarioDao: UsuarioDao,
    private val limpiarDatosLocales: suspend () -> Unit = {}
) {
    val sesion: Flow<Sesion?> = usuarioDao.observarSesion()

    suspend fun cargarToken(): Sesion? {
        val s = usuarioDao.sesion()
        TokenHolder.token = s?.token
        return s
    }

    suspend fun login(email: String, password: String): Resultado {
        val correo = email.trim().lowercase()
        return try {
            val r = api.login(LoginRequest(correo, password))
            guardarSesion(r.token, r.usuario.aUsuario(), modoDemo = false)
            Resultado.Exito("Bienvenido/a, ${r.usuario.nombre}")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Sin backend solo se entra si el modo demo está activado en build.gradle.kts
            if (e.esSinConexion() && BuildConfig.MODO_SIN_CONEXION) loginDemo(correo, password)
            else Resultado.Error(e.mensajeUsuario())
        }
    }

    /** Sin backend: permite entrar con las cuentas demo para mostrar la app. */
    private suspend fun loginDemo(email: String, password: String): Resultado {
        val usuario = usuarioDao.porEmail(email)
        return if (usuario != null && password == SeedData.PASSWORD_DEMO) {
            guardarSesion("demo-${usuario.id}", usuario, modoDemo = true)
            Resultado.Exito("Sin conexión: ingresaste en modo demo")
        } else {
            Resultado.Error("Sin conexión con el servidor. Puedes usar una cuenta demo (clave ${SeedData.PASSWORD_DEMO}).")
        }
    }

    suspend fun registrar(nombre: String, email: String, password: String, rol: Rol, institucion: String?): Resultado {
        val correo = email.trim().lowercase()
        return try {
            val r = api.registrar(RegisterRequest(nombre.trim(), correo, password, rol, institucion))
            guardarSesion(r.token, r.usuario.aUsuario(), modoDemo = false)
            Resultado.Exito("Cuenta creada")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!e.esSinConexion() || !BuildConfig.MODO_SIN_CONEXION) return Resultado.Error(e.mensajeUsuario())
            if (usuarioDao.porEmail(correo) != null) return Resultado.Error("El correo ya está registrado")
            val u = Usuario(IdLocal.nuevo(), nombre.trim(), correo, rol, institucion)
            usuarioDao.guardar(listOf(u))
            guardarSesion("demo-${u.id}", u, modoDemo = true)
            Resultado.Exito("Sin conexión: cuenta creada solo en este teléfono (modo demo)")
        }
    }

    suspend fun actualizarPerfil(nombre: String, institucion: String?, notificaciones: Boolean): Resultado {
        val actual = usuarioDao.sesion() ?: return Resultado.Error("No hay sesión")
        return operar("Perfil actualizado",
            remoto = { api.actualizarPerfil(PerfilRequest(nombre.trim(), institucion, notificaciones)) },
            guardarRemoto = { dto ->
                usuarioDao.guardarSesion(actual.copy(nombre = dto.nombre, institucion = dto.institucion, notificaciones = dto.notificaciones))
            },
            local = {
                usuarioDao.guardarSesion(actual.copy(nombre = nombre.trim(), institucion = institucion, notificaciones = notificaciones))
            })
    }

    suspend fun marcarSincronizacion(fecha: String) {
        usuarioDao.sesion()?.let { usuarioDao.guardarSesion(it.copy(ultimaSincronizacion = fecha)) }
    }

    /**
     * Al abrir la app con una sesión guardada en Room se pide un token nuevo (POST api/auth/refresh).
     * Devuelve false si el backend rechazó la sesión (token vencido o cuenta desactivada).
     */
    suspend fun renovarSesion(): Boolean {
        val actual = usuarioDao.sesion() ?: return false
        if (actual.modoDemo) return true
        return try {
            val r = api.renovarToken()
            TokenHolder.token = r.token
            usuarioDao.guardarSesion(actual.copy(token = r.token, nombre = r.usuario.nombre,
                rol = r.usuario.rol, institucion = r.usuario.institucion, recintoId = r.usuario.recintoId,
                recintoNombre = r.usuario.recintoNombre, notificaciones = r.usuario.notificaciones))
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: retrofit2.HttpException) {
            e.code() != 401 && e.code() != 403 && e.code() != 409
        } catch (e: Exception) {
            true // sin conexión: se mantiene la sesión y se reintenta al sincronizar
        }
    }

    /** Cierra la sesión y borra la copia local de Room (la próxima cuenta descarga sus datos). */
    suspend fun cerrarSesion() {
        usuarioDao.cerrarSesion()
        TokenHolder.token = null
        limpiarDatosLocales()
    }

    private suspend fun guardarSesion(token: String, u: Usuario, modoDemo: Boolean) {
        TokenHolder.token = token
        usuarioDao.guardar(listOf(u))
        usuarioDao.guardarSesion(
            Sesion(
                token = token, usuarioId = u.id, nombre = u.nombre, email = u.email, rol = u.rol,
                institucion = u.institucion, recintoId = u.recintoId, recintoNombre = u.recintoNombre,
                modoDemo = modoDemo
            )
        )
    }
}
