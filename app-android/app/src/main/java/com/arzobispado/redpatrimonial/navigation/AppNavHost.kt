package com.arzobispado.redpatrimonial.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.arzobispado.redpatrimonial.model.Rol
import com.arzobispado.redpatrimonial.ui.screens.*
import com.arzobispado.redpatrimonial.ui.screens.LoginScreen
import com.arzobispado.redpatrimonial.ui.screens.RegistroScreen
import com.arzobispado.redpatrimonial.ui.screens.SplashScreen
import com.arzobispado.redpatrimonial.ui.screens.EventoDetalleScreen
import com.arzobispado.redpatrimonial.ui.screens.EventosScreen
import com.arzobispado.redpatrimonial.ui.screens.RecorridosScreen
import com.arzobispado.redpatrimonial.ui.screens.FavoritosScreen
import com.arzobispado.redpatrimonial.ui.screens.PerfilScreen
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider
import com.arzobispado.redpatrimonial.viewmodel.SesionViewModel

/**
 * Grafo de navegación de toda la app.
 * La barra inferior cambia según el rol de la sesión (Turista, Docente, Encargado, Guía, Admin).
 */
@Composable
fun AppNavHost(
    nav: NavHostController = rememberNavController(),
    sesionVm: SesionViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val sesion by sesionVm.sesion.collectAsStateWithLifecycle()
    val entrada by nav.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route
    val menu = sesion?.rol?.let { menuPorRol(it) } ?: emptyList()
    val mostrarBarra = menu.any { it.ruta == rutaActual }

    // Navegar al inicio del rol limpiando el historial
    fun irAInicio(rol: Rol) = nav.navigate(Destinos.inicio(rol)) { popUpTo(0) { inclusive = true } }
    fun irALogin() = nav.navigate(Destinos.LOGIN) { popUpTo(0) { inclusive = true } }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (mostrarBarra) {
                NavigationBar {
                    menu.forEach { item ->
                        NavigationBarItem(
                            selected = rutaActual == item.ruta,
                            onClick = {
                                val inicio = sesion?.rol?.let { Destinos.inicio(it) } ?: item.ruta
                                nav.navigate(item.ruta) {
                                    // Vuelve a la pestaña de inicio del rol sin apilar pantallas
                                    popUpTo(inicio) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icono, item.etiqueta) },
                            label = { Text(item.etiqueta, maxLines = 1) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Destinos.SPLASH,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding)
        ) {
            // ---------------- Autenticación ----------------
            composable(Destinos.SPLASH) {
                SplashScreen(listo = sesionVm.listo) {
                    sesionVm.rolInicial?.let { irAInicio(it) } ?: irALogin()
                }
            }
            composable(Destinos.LOGIN) {
                // Al entrar se descargan del backend los datos de la cuenta (visitas, rutas, favoritos...)
                LoginScreen(onIngresar = { sesionVm.sincronizar(silencioso = true); irAInicio(it) },
                    onRegistro = { nav.navigate(Destinos.REGISTRO) })
            }
            composable(Destinos.REGISTRO) {
                RegistroScreen(onRegistrado = { sesionVm.sincronizar(silencioso = true); irAInicio(it) },
                    onVolver = { nav.popBackStack() })
            }

            // ---------------- Exploración (Turista / Docente) ----------------
            composable(Destinos.HOME) {
                HomeScreen(nav, sesionVm.sincronizando, onSincronizar = { sesionVm.sincronizar() })
            }
            composable(Destinos.MAPA) { MapaScreen(nav) }
            composable(Destinos.CERCANOS) { CercanosScreen(nav) }
            composable(Destinos.BUSCAR) { BuscarScreen(nav) }
            composable(Destinos.NOVEDADES) { NovedadesScreen(nav) }
            composable(Destinos.RECINTO, listOf(navArgument("recintoId") { type = NavType.LongType })) {
                FichaRecintoScreen(nav)
            }
            composable(Destinos.GALERIA, listOf(
                navArgument("recintoId") { type = NavType.LongType },
                navArgument("indice") { type = NavType.IntType }
            )) { e -> GaleriaScreen(nav, e.arguments?.getInt("indice") ?: 0) }
            composable(Destinos.EVENTOS) { EventosScreen(nav) }
            composable(Destinos.EVENTO, listOf(navArgument("eventoId") { type = NavType.LongType })) { EventoDetalleScreen(nav) }
            composable(Destinos.RUTAS) { RutasScreen(nav) }
            composable(Destinos.RUTA, listOf(navArgument("rutaId") { type = NavType.LongType })) { RutaDetalleScreen(nav) }
            composable(Destinos.SEGUIR_RUTA, listOf(navArgument("rutaId") { type = NavType.LongType })) { SeguirRutaScreen(nav) }
            composable(Destinos.CREAR_RUTA, listOf(
                navArgument("oficial") { type = NavType.BoolType; defaultValue = false },
                navArgument("rutaId") { type = NavType.LongType; defaultValue = -1L },
                navArgument("recintoId") { type = NavType.LongType; defaultValue = -1L }
            )) { CrearRutaScreen(nav) }
            composable(Destinos.FAVORITOS) { FavoritosScreen(nav) }
            composable(Destinos.PERFIL) {
                PerfilScreen(nav, onSincronizar = { sesionVm.sincronizar() },
                    onCerrarSesion = { sesionVm.cerrarSesion { irALogin() } })
            }

            // ---------------- Docente ----------------
            composable(Destinos.SALIDAS) { SalidasScreen(nav) }
            composable(Destinos.PLANIFICAR) { PlanificarSalidaScreen(nav) }
            composable(Destinos.AGENDAR, listOf(
                navArgument("recintoId") { type = NavType.LongType; defaultValue = -1L },
                navArgument("visitaId") { type = NavType.LongType; defaultValue = -1L },
                navArgument("salidaId") { type = NavType.LongType; defaultValue = -1L }
            )) { AgendarVisitaScreen(nav) }
            composable(Destinos.VISITA, listOf(navArgument("visitaId") { type = NavType.LongType })) { VisitaDetalleScreen(nav) }

            // ---------------- Encargado ----------------
            composable(Destinos.PANEL_ENCARGADO) { PanelEncargadoScreen(nav) }
            composable(Destinos.RECINTO_FORM, listOf(navArgument("recintoId") { type = NavType.LongType })) { RecintoFormScreen(nav) }
            composable(Destinos.APERTURA) { AperturaEspecialScreen(nav) }
            composable(Destinos.EVENTO_FORM, listOf(
                navArgument("eventoId") { type = NavType.LongType; defaultValue = -1L }
            )) { EventoFormScreen(nav) }
            composable(Destinos.AVISO_FORM) { AvisoFormScreen(nav) }
            composable(Destinos.PUBLICACIONES) { PublicacionesScreen(nav) }
            composable(Destinos.SOLICITUDES) { SolicitudesScreen(nav) }
            composable(Destinos.GUIAS) { GuiasScreen(nav) }

            // ---------------- Guía ----------------
            composable(Destinos.RECORRIDOS) { RecorridosScreen(nav) }

            // ---------------- Administrador ----------------
            composable(Destinos.PANEL_ADMIN) { PanelAdminScreen(nav) }
            composable(Destinos.ADMIN_RECINTOS) { GestionRecintosScreen(nav) }
            composable(Destinos.ADMIN_USUARIOS) { UsuariosScreen(nav) }
            composable(Destinos.ADMIN_RUTAS) { RutasOficialesScreen(nav) }
            composable(Destinos.MODERACION) { ModeracionScreen(nav) }
        }
    }
}
