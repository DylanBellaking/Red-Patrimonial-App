@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.arzobispado.redpatrimonial.model.*
import com.arzobispado.redpatrimonial.navigation.Destinos
import com.arzobispado.redpatrimonial.ui.components.*
import com.arzobispado.redpatrimonial.ui.components.RutaCard
import com.arzobispado.redpatrimonial.ui.theme.colorEstado
import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.util.GeoUtils
import com.arzobispado.redpatrimonial.viewmodel.AdminViewModel
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider

/** Panel del Administrador de la Red: resumen y accesos. */
@Composable
fun PanelAdminScreen(nav: NavHostController, vm: AdminViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val recintos by vm.recintos.collectAsStateWithLifecycle()
    val usuarios by vm.usuarios.collectAsStateWithLifecycle()
    val rutas by vm.rutas.collectAsStateWithLifecycle()
    val eventos by vm.eventos.collectAsStateWithLifecycle()
    val avisos by vm.avisos.collectAsStateWithLifecycle()

    Pantalla("Administración de la Red") { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text("Resumen", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Indicador("Recintos", recintos.count { it.activo }.toString(), Icons.Default.AccountBalance, Modifier.weight(1f))
                Indicador("Usuarios", usuarios.size.toString(), Icons.Default.SupervisorAccount, Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Indicador("Rutas oficiales", rutas.size.toString(), Icons.Default.Directions, Modifier.weight(1f))
                Indicador("Publicaciones", (eventos.size + avisos.size).toString(), Icons.Default.Announcement, Modifier.weight(1f))
            }
            TituloSeccion("Estado de la red")
            EstadoRecinto.entries.forEach { e ->
                val n = recintos.count { it.estado == e && it.activo }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                    EstadoChip(e); Spacer(Modifier.width(8.dp)); Text("$n recinto(s)")
                }
            }
            TituloSeccion("Gestión")
            listOf(
                Triple("Gestionar recintos (nodos)", Icons.Default.AccountBalance, Destinos.ADMIN_RECINTOS),
                Triple("Encargados y roles", Icons.Default.SupervisorAccount, Destinos.ADMIN_USUARIOS),
                Triple("Rutas patrimoniales oficiales", Icons.Default.Directions, Destinos.ADMIN_RUTAS),
                Triple("Moderar publicaciones", Icons.Default.Gavel, Destinos.MODERACION),
                Triple("Ver mapa de la red", Icons.Default.Map, Destinos.MAPA),
            ).forEach { (t, i, r) ->
                ElevatedCard(onClick = { nav.navigate(r) }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    ListItem(headlineContent = { Text(t) }, leadingContent = { Icon(i, null) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, null) })
                }
            }
        }
    }
}

@Composable
private fun Indicador(titulo: String, valor: String, icono: ImageVector, modifier: Modifier) {
    ElevatedCard(modifier) {
        Column(Modifier.padding(14.dp)) {
            Icon(icono, null, tint = MaterialTheme.colorScheme.primary)
            Text(valor, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(titulo, style = MaterialTheme.typography.bodySmall)
        }
    }
}
