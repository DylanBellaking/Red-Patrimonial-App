@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.arzobispado.redpatrimonial.model.MedioTraslado
import com.arzobispado.redpatrimonial.model.Rol
import com.arzobispado.redpatrimonial.model.Ruta
import com.arzobispado.redpatrimonial.navigation.Destinos
import com.arzobispado.redpatrimonial.ui.components.*
import com.arzobispado.redpatrimonial.ui.theme.ColorAbierto
import com.arzobispado.redpatrimonial.ui.theme.colorEstado
import com.arzobispado.redpatrimonial.util.GeoUtils
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider
import com.arzobispado.redpatrimonial.viewmodel.CrearRutaViewModel
import com.arzobispado.redpatrimonial.viewmodel.RutaDetalleViewModel
import com.arzobispado.redpatrimonial.viewmodel.RutasViewModel

/** CU-13: seguir la ruta en terreno, parada por parada. */
@Composable
fun SeguirRutaScreen(nav: NavHostController, vm: RutaDetalleViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val ruta by vm.ruta.collectAsStateWithLifecycle()
    val progreso by vm.progreso.collectAsStateWithLifecycle()
    val r = ruta ?: return
    val visitadas = progreso?.visitadas ?: emptyList()
    val siguiente = vm.siguienteParada(r, visitadas)

    Pantalla("En ruta: ${r.nombre}", onVolver = { vm.abandonar(); nav.popBackStack() },
        mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            LinearProgressIndicator(progress = { if (r.paradas.isEmpty()) 0f else visitadas.size.toFloat() / r.paradas.size },
                modifier = Modifier.fillMaxWidth())
            MapaOsm(
                siguiente?.first?.latitud ?: r.paradas.first().latitud,
                siguiente?.first?.longitud ?: r.paradas.first().longitud,
                r.paradas.map { MarcadorMapa(it.recintoId, it.latitud, it.longitud, "${it.orden}. ${it.recintoNombre}",
                    color = if (it.recintoId in visitadas) ColorAbierto else colorEstado(it.estado)) },
                Modifier.fillMaxWidth().weight(1f),
                zoom = 16.0,
                ruta = r.paradas.map { it.latitud to it.longitud }
            )
            ElevatedCard(Modifier.fillMaxWidth().padding(12.dp)) {
                Column(Modifier.padding(16.dp)) {
                    if (siguiente == null) {
                        Text("¡Ruta completada! 🎉", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Visitaste las ${r.paradas.size} paradas.")
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { vm.reiniciar() }, Modifier.weight(1f)) { Text("Reiniciar") }
                            Button(onClick = { nav.popBackStack() }, Modifier.weight(1f)) { Text("Terminar") }
                        }
                    } else {
                        val (p, min) = siguiente
                        Text("Siguiente parada (${visitadas.size + 1}/${r.paradas.size})", style = MaterialTheme.typography.labelLarge)
                        Text(p.recintoNombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("≈ $min min ${r.medio.etiqueta.lowercase()}", color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { nav.navigate(Destinos.recinto(p.recintoId)) }, Modifier.weight(1f)) { Text("Ver ficha") }
                            Button(onClick = { vm.marcarVisitada(p.recintoId) }, Modifier.weight(1f)) {
                                Icon(Icons.Default.Check, null); Spacer(Modifier.width(4.dp)); Text("Visitada")
                            }
                        }
                        TextButton(onClick = { vm.abandonar(); nav.popBackStack() }) { Text("Abandonar (se guarda el progreso)") }
                    }
                    // Lista compacta de paradas
                    r.paradas.forEach { pa ->
                        Text("${pa.orden}. ${pa.recintoNombre}", style = MaterialTheme.typography.bodySmall,
                            textDecoration = if (pa.recintoId in visitadas) TextDecoration.LineThrough else null)
                    }
                }
            }
        }
    }
}
