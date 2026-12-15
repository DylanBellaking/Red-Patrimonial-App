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
fun CercanosScreen(nav: NavHostController, vm: ExplorarViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val recintos by vm.recintos.collectAsStateWithLifecycle()
    val cercanos = vm.cercanos(recintos)
    PedirUbicacion { vm.ubicacionGps = it } // GPS del teléfono

    Pantalla("Recintos cercanos", onVolver = { nav.popBackStack() }, mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(8.dp))
            Text("Distancias desde ${vm.origenDistancias}", style = MaterialTheme.typography.labelLarge)
            Text("Radio: ${vm.radioKm.toInt()} km", style = MaterialTheme.typography.bodyMedium)
            Slider(value = vm.radioKm.toFloat(), onValueChange = { vm.radioKm = it.toDouble() }, valueRange = 1f..30f, steps = 28)
            if (cercanos.isEmpty()) {
                // Flujo alternativo CU-06
                EstadoVacio(Icons.Default.LocationSearching, "No hay recintos en ${vm.radioKm.toInt()} km",
                    "Prueba ampliando el radio de búsqueda")
                OutlinedButton(onClick = { vm.radioKm = (vm.radioKm + 5).coerceAtMost(30.0) },
                    modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Ampliar radio") }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                    items(cercanos, key = { it.first.id }) { (r, d) ->
                        RecintoCard(r, d) { nav.navigate(Destinos.recinto(r.id)) }
                    }
                }
            }
        }
    }
}
