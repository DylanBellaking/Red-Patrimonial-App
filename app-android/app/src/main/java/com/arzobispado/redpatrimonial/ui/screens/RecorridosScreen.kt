@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.arzobispado.redpatrimonial.model.EstadoAsignacion
import com.arzobispado.redpatrimonial.navigation.Destinos
import com.arzobispado.redpatrimonial.ui.components.EstadoVacio
import com.arzobispado.redpatrimonial.ui.components.Pantalla
import com.arzobispado.redpatrimonial.ui.components.TituloSeccion
import com.arzobispado.redpatrimonial.ui.components.VisitaCard
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider
import com.arzobispado.redpatrimonial.viewmodel.GuiaViewModel

/** CU-30: recorridos asignados al guía, ordenados por fecha. Al tocar uno se confirma/rechaza (CU-31). */
@Composable
fun RecorridosScreen(nav: NavHostController, vm: GuiaViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val recorridos by vm.recorridos.collectAsStateWithLifecycle()
    val sesion by vm.sesion.collectAsStateWithLifecycle()
    val pendientes = recorridos.filter { it.estadoAsignacion == EstadoAsignacion.PENDIENTE_CONFIRMACION }
    val confirmados = recorridos.filter { it.estadoAsignacion == EstadoAsignacion.CONFIRMADA }

    Pantalla("Mis recorridos") { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Text("Hola, ${sesion?.nombre ?: ""}", style = MaterialTheme.typography.titleLarge)
                sesion?.recintoNombre?.let { Text("Guía en $it", style = MaterialTheme.typography.bodyMedium) }
            }
            if (recorridos.isEmpty()) item { EstadoVacio(Icons.Default.Assignment, "Sin recorridos asignados", "Te avisaremos cuando un encargado te asigne una visita") }
            if (pendientes.isNotEmpty()) item { TituloSeccion("Por confirmar (${pendientes.size})") }
            items(pendientes, key = { "p${it.id}" }) { v -> VisitaCard(v, mostrarDocente = true) { nav.navigate(Destinos.visita(v.id)) } }
            if (confirmados.isNotEmpty()) item { TituloSeccion("Confirmados") }
            items(confirmados, key = { "c${it.id}" }) { v -> VisitaCard(v, mostrarDocente = true) { nav.navigate(Destinos.visita(v.id)) } }
        }
    }
}
