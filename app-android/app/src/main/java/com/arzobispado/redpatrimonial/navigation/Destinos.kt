package com.arzobispado.redpatrimonial.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.arzobispado.redpatrimonial.model.Rol

/** Rutas de navegación (strings) y sus constructores con argumentos. */
object Destinos {
    // Autenticación
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTRO = "registro"

    // Turista / Docente: exploración
    const val HOME = "home"
    const val MAPA = "mapa"
    const val CERCANOS = "cercanos"
    const val BUSCAR = "buscar"
    const val NOVEDADES = "novedades"
    const val RECINTO = "recinto/{recintoId}"
    const val GALERIA = "galeria/{recintoId}/{indice}"
    const val EVENTOS = "eventos"
    const val EVENTO = "evento/{eventoId}"
    const val RUTAS = "rutas"
    const val RUTA = "ruta/{rutaId}"
    const val SEGUIR_RUTA = "seguir_ruta/{rutaId}"
    const val CREAR_RUTA = "crear_ruta?oficial={oficial}&rutaId={rutaId}&recintoId={recintoId}"
    const val FAVORITOS = "favoritos"
    const val PERFIL = "perfil"

    // Docente
    const val SALIDAS = "salidas"
    const val PLANIFICAR = "planificar_salida"
    const val AGENDAR = "agendar?recintoId={recintoId}&visitaId={visitaId}&salidaId={salidaId}"
    const val VISITA = "visita/{visitaId}"

    // Encargado
    const val PANEL_ENCARGADO = "encargado"
    const val RECINTO_FORM = "recinto_form/{recintoId}"
    const val APERTURA = "apertura_especial"
    const val EVENTO_FORM = "evento_form?eventoId={eventoId}"
    const val AVISO_FORM = "aviso_form"
    const val PUBLICACIONES = "publicaciones"
    const val SOLICITUDES = "solicitudes"
    const val GUIAS = "guias"

    // Guía
    const val RECORRIDOS = "recorridos"

    // Administrador
    const val PANEL_ADMIN = "admin"
    const val ADMIN_RECINTOS = "admin_recintos"
    const val ADMIN_USUARIOS = "admin_usuarios"
    const val ADMIN_RUTAS = "admin_rutas"
    const val MODERACION = "moderacion"

    fun recinto(id: Long) = "recinto/$id"
    fun galeria(id: Long, indice: Int) = "galeria/$id/$indice"
    fun evento(id: Long) = "evento/$id"
    fun ruta(id: Long) = "ruta/$id"
    fun seguirRuta(id: Long) = "seguir_ruta/$id"
    fun crearRuta(oficial: Boolean = false, rutaId: Long = -1, recintoId: Long = -1) =
        "crear_ruta?oficial=$oficial&rutaId=$rutaId&recintoId=$recintoId"
    fun agendar(recintoId: Long = -1, visitaId: Long = -1, salidaId: Long = -1) =
        "agendar?recintoId=$recintoId&visitaId=$visitaId&salidaId=$salidaId"
    fun visita(id: Long) = "visita/$id"
    fun recintoForm(id: Long) = "recinto_form/$id"
    fun eventoForm(id: Long = -1) = "evento_form?eventoId=$id"

    /** Pantalla de inicio según el rol (CU-02: "carga la vista correspondiente"). */
    fun inicio(rol: Rol) = when (rol) {
        Rol.TURISTA, Rol.DOCENTE -> HOME
        Rol.ENCARGADO -> PANEL_ENCARGADO
        Rol.GUIA -> RECORRIDOS
        Rol.ADMIN -> PANEL_ADMIN
    }
}

data class ItemMenu(val ruta: String, val etiqueta: String, val icono: ImageVector)

/** Barra inferior distinta para cada rol. */
fun menuPorRol(rol: Rol): List<ItemMenu> = when (rol) {
    Rol.TURISTA -> listOf(
        ItemMenu(Destinos.HOME, "Inicio", Icons.Default.Home),
        ItemMenu(Destinos.MAPA, "Mapa", Icons.Default.Map),
        ItemMenu(Destinos.EVENTOS, "Eventos", Icons.Default.Event),
        ItemMenu(Destinos.RUTAS, "Rutas", Icons.Default.Directions),
        ItemMenu(Destinos.PERFIL, "Perfil", Icons.Default.Person),
    )
    Rol.DOCENTE -> listOf(
        ItemMenu(Destinos.HOME, "Inicio", Icons.Default.Home),
        ItemMenu(Destinos.MAPA, "Mapa", Icons.Default.Map),
        ItemMenu(Destinos.SALIDAS, "Salidas", Icons.Default.School),
        ItemMenu(Destinos.RUTAS, "Rutas", Icons.Default.Directions),
        ItemMenu(Destinos.PERFIL, "Perfil", Icons.Default.Person),
    )
    Rol.ENCARGADO -> listOf(
        ItemMenu(Destinos.PANEL_ENCARGADO, "Mi recinto", Icons.Default.AccountBalance),
        ItemMenu(Destinos.SOLICITUDES, "Solicitudes", Icons.Default.Assignment),
        ItemMenu(Destinos.PUBLICACIONES, "Publicac.", Icons.Default.Announcement),
        ItemMenu(Destinos.MAPA, "Mapa", Icons.Default.Map),
        ItemMenu(Destinos.PERFIL, "Perfil", Icons.Default.Person),
    )
    Rol.GUIA -> listOf(
        ItemMenu(Destinos.RECORRIDOS, "Recorridos", Icons.Default.Assignment),
        ItemMenu(Destinos.MAPA, "Mapa", Icons.Default.Map),
        ItemMenu(Destinos.EVENTOS, "Eventos", Icons.Default.Event),
        ItemMenu(Destinos.PERFIL, "Perfil", Icons.Default.Person),
    )
    Rol.ADMIN -> listOf(
        ItemMenu(Destinos.PANEL_ADMIN, "Panel", Icons.Default.Dashboard),
        ItemMenu(Destinos.ADMIN_RECINTOS, "Recintos", Icons.Default.AccountBalance),
        ItemMenu(Destinos.ADMIN_USUARIOS, "Usuarios", Icons.Default.SupervisorAccount),
        ItemMenu(Destinos.MODERACION, "Moderación", Icons.Default.Gavel),
        ItemMenu(Destinos.PERFIL, "Perfil", Icons.Default.Person),
    )
}
