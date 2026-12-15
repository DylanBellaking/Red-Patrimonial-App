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

/** CU-12 Trazar ruta personalizada (y CU-34 ruta oficial si oficial = true). */
@Composable
fun CrearRutaScreen(nav: NavHostController, vm: CrearRutaViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val recintos by vm.recintos.collectAsStateWithLifecycle()
    var agregando by remember { mutableStateOf(false) }
    val titulo = when {
        vm.oficial && vm.esEdicion -> "Editar ruta oficial"
        vm.oficial -> "Nueva ruta oficial"
        else -> "Trazar mi ruta"
    }

    Pantalla(titulo, onVolver = { nav.popBackStack() }, mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                CampoTexto(vm.nombre, { vm.nombre = it }, "Nombre de la ruta", error = vm.errorNombre)
                if (vm.oficial) {
                    CampoTexto(vm.descripcion, { vm.descripcion = it }, "Descripción", lineas = 2)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(vm.publicada, { vm.publicada = it }); Text("Publicada (visible para todos)")
                    }
                }
                Text("Medio de traslado", style = MaterialTheme.typography.labelLarge)
                SelectorChips(MedioTraslado.entries, vm.medio, { it.etiqueta }, { if (it != null) vm.medio = it })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(vm.optimizar, { vm.optimizar = it }); Text("Ordenar paradas automáticamente")
                }
                TituloSeccion("Paradas (${vm.seleccionados.size})") {
                    TextButton(onClick = { agregando = true }) { Icon(Icons.Default.Add, null); Text("Agregar") }
                }
                if (vm.seleccionados.isEmpty()) Text("Agrega al menos 2 recintos", style = MaterialTheme.typography.bodySmall)
            }
            itemsIndexed(vm.seleccionados.toList(), key = { _, id -> id }) { i, id ->
                val rec = recintos.firstOrNull { it.id == id }
                ListItem(
                    headlineContent = { Text("${i + 1}. ${rec?.nombre ?: "Recinto $id"}") },
                    supportingContent = { rec?.let { EstadoChip(it.estado) } },
                    trailingContent = {
                        Row {
                            IconButton(onClick = { vm.mover(i, -1) }, enabled = i > 0) { Icon(Icons.Default.KeyboardArrowUp, "Subir") }
                            IconButton(onClick = { vm.mover(i, 1) }, enabled = i < vm.seleccionados.lastIndex) { Icon(Icons.Default.KeyboardArrowDown, "Bajar") }
                            IconButton(onClick = { vm.alternar(id) }) { Icon(Icons.Default.Close, "Quitar") }
                        }
                    }
                )
            }
            item {
                OutlinedButton(onClick = vm::calcular, Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Timeline, null); Spacer(Modifier.width(8.dp)); Text("Calcular recorrido y tiempos")
                }
            }
            vm.resultado?.let { r ->
                item {
                    MapaOsm(r.paradas.first().latitud, r.paradas.first().longitud,
                        r.paradas.map { MarcadorMapa(it.recintoId, it.latitud, it.longitud, "${it.orden}. ${it.recintoNombre}", color = colorEstado(it.estado)) },
                        Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(16.dp)),
                        zoom = 13.0, ruta = r.paradas.map { it.latitud to it.longitud })
                    Text("Tiempo estimado: ${GeoUtils.formatearDuracion(r.duracionEstimadaMin)} · ${GeoUtils.formatearDistancia(r.distanciaKm)}",
                        style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
                    r.paradas.forEach { p ->
                        Text("${p.orden}. ${p.recintoNombre}" + if (p.orden > 1) "  (+${p.minutosDesdeAnterior} min)" else "",
                            style = MaterialTheme.typography.bodySmall)
                    }
                    // Flujo alternativo CU-12: recinto cerrado
                    r.advertencias.forEach { Text("⚠ $it", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { vm.guardar { nav.popBackStack() } }, Modifier.fillMaxWidth().height(50.dp), enabled = !vm.procesando) {
                        Icon(Icons.Default.Save, null); Spacer(Modifier.width(8.dp)); Text("Guardar ruta")
                    }
                }
            }
        }
    }

    if (agregando) {
        // Selector de recintos para agregar a la ruta
        ModalBottomSheet(onDismissRequest = { agregando = false }) {
            Text("Selecciona recintos", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
            LazyColumn(Modifier.heightIn(max = 480.dp)) {
                items(recintos, key = { it.id }) { rec ->
                    ListItem(
                        headlineContent = { Text(rec.nombre) },
                        supportingContent = { Text("${rec.comuna ?: ""} · ${rec.estado.etiqueta}") },
                        leadingContent = { Checkbox(rec.id in vm.seleccionados, { vm.alternar(rec.id) }) }
                    )
                }
            }
            TextButton(onClick = { agregando = false }, Modifier.align(Alignment.End).padding(16.dp)) { Text("Listo") }
        }
    }
}
