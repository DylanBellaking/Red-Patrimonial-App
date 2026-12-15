@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.screens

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
import com.arzobispado.redpatrimonial.util.PedirUbicacion
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider
import com.arzobispado.redpatrimonial.viewmodel.ExplorarViewModel

// ============================ HOME ============================

@Composable
fun MapaScreen(nav: NavHostController, vm: ExplorarViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val recintos by vm.recintos.collectAsStateWithLifecycle()
    val avisos by vm.avisos.collectAsStateWithLifecycle()
    val eventos by vm.eventos.collectAsStateWithLifecycle()
    var seleccionado by remember { mutableStateOf<Recinto?>(null) }

    val visibles = vm.filtrar(recintos)
    PedirUbicacion { vm.ubicacionGps = it } // GPS del teléfono
    val centro = vm.centro()

    Pantalla("Mapa patrimonial", mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado,
        acciones = { IconButton(onClick = { nav.navigate(Destinos.CERCANOS) }) { Icon(Icons.Default.List, "Lista cercanos") } }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            MapaOsm(
                centroLat = centro.lat, centroLng = centro.lng,
                marcadores = visibles.map { r ->
                    val aviso = avisos.firstOrNull { it.recintoId == r.id }
                    val evento = if (vm.mostrarEventosEnMapa) eventos.firstOrNull { it.recintoId == r.id } else null
                    MarcadorMapa(r.id, r.latitud, r.longitud, r.nombre,
                        listOfNotNull(r.estado.etiqueta, aviso?.let { "Aviso: ${it.mensaje}" },
                            evento?.let { "Evento: ${it.titulo}" }).joinToString("\n"),
                        colorEstado(r.estado))
                },
                onMarcadorClick = { id -> seleccionado = recintos.firstOrNull { it.id == id } },
                modifier = Modifier.fillMaxSize()
            )
            // Filtros por estado + capa de eventos
            Column(Modifier.align(Alignment.TopStart).padding(8.dp)) {
                Surface(shape = RoundedCornerShape(24.dp), tonalElevation = 4.dp, shadowElevation = 4.dp) {
                    SelectorChips(EstadoRecinto.entries, vm.filtroEstado, { it.etiqueta }, { vm.filtroEstado = it },
                        permitirNinguno = true, modifier = Modifier.padding(horizontal = 8.dp))
                }
                Spacer(Modifier.height(6.dp))
                FilterChip(selected = vm.mostrarEventosEnMapa, onClick = { vm.mostrarEventosEnMapa = !vm.mostrarEventosEnMapa },
                    label = { Text("Capa de eventos") }, leadingIcon = { Icon(Icons.Default.Event, null) })
            }
            // Resumen del recinto tocado (CU-05 paso 5)
            seleccionado?.let { r ->
                ElevatedCard(Modifier.align(Alignment.BottomCenter).padding(12.dp).fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(r.nombre, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            IconButton(onClick = { seleccionado = null }) { Icon(Icons.Default.Close, "Cerrar") }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            EstadoChip(r.estado)
                            Spacer(Modifier.width(8.dp))
                            Text("${GeoUtils.formatearDistancia(GeoUtils.distanciaKm(centro.lat, centro.lng, r.latitud, r.longitud))} de ${if (vm.usandoGps) "tu ubicación" else "Plaza de Armas"}",
                                style = MaterialTheme.typography.labelMedium)
                        }
                        Text(r.horarioRegular ?: "", style = MaterialTheme.typography.bodySmall)
                        avisos.firstOrNull { it.recintoId == r.id }?.let {
                            Text("⚠ ${it.mensaje}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { nav.navigate(Destinos.recinto(r.id)) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Ver ficha patrimonial")
                        }
                    }
                }
            }
        }
    }
}
