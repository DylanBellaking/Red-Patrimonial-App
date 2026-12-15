@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.arzobispado.redpatrimonial.model.*
import com.arzobispado.redpatrimonial.navigation.Destinos
import com.arzobispado.redpatrimonial.ui.components.*
import com.arzobispado.redpatrimonial.ui.theme.colorEstado
import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.util.GeoUtils
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider
import com.arzobispado.redpatrimonial.viewmodel.ExplorarViewModel

// ============================ HOME ============================

@Composable
fun NovedadesScreen(nav: NavHostController, vm: ExplorarViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val avisos by vm.avisos.collectAsStateWithLifecycle()
    val eventos by vm.eventos.collectAsStateWithLifecycle()
    val bloques by vm.bloques.collectAsStateWithLifecycle()
    val recintos by vm.recintos.collectAsStateWithLifecycle()
    val sesion by vm.sesion.collectAsStateWithLifecycle()
    val notificaciones by vm.notificaciones.collectAsStateWithLifecycle()
    val semana = vm.eventosSemana(eventos)
    LaunchedEffect(Unit) { vm.abrirNovedades() } // GET y PATCH api/notificaciones

    Pantalla("Novedades", onVolver = { nav.popBackStack() }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (sesion?.notificaciones == false) {
                item {
                    Card { Text("Las notificaciones están desactivadas: las novedades solo se ven aquí. Puedes activarlas en tu Perfil.",
                        Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall) }
                }
            }
            // CU-15: notificaciones de la cuenta (las crea el backend)
            if (notificaciones.isNotEmpty()) {
                item { TituloSeccion("Tus notificaciones (${notificaciones.size})") }
                items(notificaciones.take(10), key = { "n${it.id}" }) { n ->
                    ListItem(
                        headlineContent = { Text(n.titulo, fontWeight = if (n.leida) FontWeight.Normal else FontWeight.SemiBold) },
                        supportingContent = { Text("${n.mensaje}\n${Fechas.fechaHoraLegible(n.creadoEn.take(19))}") },
                        leadingContent = { Icon(if (n.leida) Icons.Default.Notifications else Icons.Default.NotificationsActive, null) },
                        modifier = Modifier.clip(RoundedCornerShape(12.dp)).let { m ->
                            n.recintoId?.let { id -> m.clickable { nav.navigate(Destinos.recinto(id)) } } ?: m
                        }
                    )
                }
            }

            item { TituloSeccion("Avisos vigentes (${avisos.size})") }
            if (avisos.isEmpty()) item { Text("No hay avisos activos") }
            items(avisos, key = { "a${it.id}" }) { a -> AvisoCard(a, onClick = { nav.navigate(Destinos.recinto(a.recintoId)) }) }

            item { TituloSeccion("Aperturas especiales") }
            if (bloques.isEmpty()) item { Text("No hay aperturas especiales programadas") }
            items(bloques, key = { "b${it.id}" }) { b ->
                val r = recintos.firstOrNull { it.id == b.recintoId }
                ListItem(
                    headlineContent = { Text(r?.nombre ?: "Recinto ${b.recintoId}") },
                    supportingContent = { Text("${Fechas.fechaLegible(b.fecha)} · ${Fechas.horaLegible(b.horaInicio)} a ${Fechas.horaLegible(b.horaFin)}\n${b.observacion ?: ""}") },
                    leadingContent = { Icon(Icons.Default.LockOpen, null) },
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                )
            }

            item { TituloSeccion("Eventos de esta semana") }
            if (semana.isEmpty()) item { Text("Sin eventos esta semana") }
            items(semana, key = { "e${it.id}" }) { e -> EventoCard(e) { nav.navigate(Destinos.evento(e.id)) } }
        }
    }
}
