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

/** CU-16: planificar salida pedagógica sobre una ruta sugerida o propia. */
@Composable
fun PlanificarSalidaScreen(nav: NavHostController, vm: DocenteViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val rutas by vm.rutas.collectAsStateWithLifecycle()
    Pantalla("Planificar salida", onVolver = { nav.popBackStack() }, mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            CampoTexto(vm.nombre, { vm.nombre = it }, "Nombre de la salida", error = vm.errores["nombre"])
            CampoFecha(vm.fecha, { vm.fecha = it }, "Fecha", error = vm.errores["fecha"])
            CampoTexto(vm.grupo, { vm.grupo = it.filter(Char::isDigit) }, "Tamaño del grupo", error = vm.errores["grupo"],
                teclado = KeyboardOptions(keyboardType = KeyboardType.Number))
            CampoTexto(vm.objetivo, { vm.objetivo = it }, "Objetivo pedagógico", lineas = 3)

            TituloSeccion("Ruta de la salida") {
                TextButton(onClick = { nav.navigate(Destinos.crearRuta()) }) { Text("Armar una propia") }
            }
            if (rutas.isEmpty()) Text("No hay rutas disponibles")
            rutas.forEach { r ->
                val sel = vm.rutaSeleccionada?.id == r.id
                RutaCard(r, onClick = { vm.rutaSeleccionada = if (sel) null else r }, extra = {
                    RadioButton(selected = sel, onClick = { vm.rutaSeleccionada = if (sel) null else r })
                })
                Spacer(Modifier.height(6.dp))
            }
            vm.rutaSeleccionada?.let { r ->
                // CU-16 paso 4: duración total y verificación de horarios
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Duración total estimada: ${GeoUtils.formatearDuracion(r.duracionEstimadaMin)}")
                        if (r.advertencias.isEmpty()) Text("Todos los recintos están abiertos actualmente")
                        r.advertencias.forEach { Text("⚠ $it — considera otra fecha o recinto", color = MaterialTheme.colorScheme.error) }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick = { vm.guardarSalida { nav.popBackStack() } }, enabled = !vm.procesando,
                modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Guardar plan") }
        }
    }
}
