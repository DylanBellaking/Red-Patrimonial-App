@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.arzobispado.redpatrimonial.model.*
import com.arzobispado.redpatrimonial.navigation.Destinos
import com.arzobispado.redpatrimonial.ui.components.*
import com.arzobispado.redpatrimonial.ui.components.RutaCard
import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.util.GeoUtils
import com.arzobispado.redpatrimonial.viewmodel.AgendarVisitaViewModel
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider
import com.arzobispado.redpatrimonial.viewmodel.DocenteViewModel

/** CU-19: estado de salidas y agendamientos. */
@Composable
fun SalidasScreen(nav: NavHostController, vm: DocenteViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val salidas by vm.salidas.collectAsStateWithLifecycle()
    val visitas by vm.visitas.collectAsStateWithLifecycle()

    Pantalla("Mis salidas", fab = {
        ExtendedFloatingActionButton(
            onClick = { if (vm.pestana == 0) nav.navigate(Destinos.PLANIFICAR) else nav.navigate(Destinos.agendar()) },
            icon = { Icon(Icons.Default.Add, null) },
            text = { Text(if (vm.pestana == 0) "Planificar salida" else "Solicitar visita") })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = vm.pestana) {
                Tab(vm.pestana == 0, { vm.pestana = 0 }, text = { Text("Salidas (${salidas.size})") })
                Tab(vm.pestana == 1, { vm.pestana = 1 }, text = { Text("Visitas (${visitas.size})") })
            }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (vm.pestana == 0) {
                    if (salidas.isEmpty()) item { EstadoVacio(Icons.Default.School, "Sin salidas planificadas", "Arma una salida pedagógica sobre una ruta") }
                    items(salidas, key = { it.id }) { s ->
                        val visitasSalida = visitas.filter { it.salidaId == s.id }
                        ElevatedCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp)) {
                                Text(s.nombre, style = MaterialTheme.typography.titleMedium)
                                Text("${Fechas.fechaLegible(s.fecha)} · ${s.tamanoGrupo} estudiantes", style = MaterialTheme.typography.bodyMedium)
                                s.objetivo?.let { Text("Objetivo: $it", style = MaterialTheme.typography.bodySmall) }
                                s.rutaNombre?.let { Text("Ruta: $it · ${GeoUtils.formatearDuracion(s.duracionTotalMin ?: 0)}",
                                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary) }
                                s.advertencias.forEach { Text("⚠ $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
                                Text("${visitasSalida.size} visita(s) solicitada(s)", style = MaterialTheme.typography.bodySmall)
                                Row {
                                    s.rutaId?.let { id -> TextButton(onClick = { nav.navigate(Destinos.ruta(id)) }) { Text("Ver ruta") } }
                                    TextButton(onClick = { nav.navigate(Destinos.agendar(salidaId = s.id)) }) { Text("Agendar visita") }
                                }
                            }
                        }
                    }
                } else {
                    if (visitas.isEmpty()) item { EstadoVacio(Icons.Default.EventNote, "Sin visitas solicitadas") }
                    items(visitas, key = { it.id }) { v -> VisitaCard(v) { nav.navigate(Destinos.visita(v.id)) } }
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }
}
