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
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider
import com.arzobispado.redpatrimonial.viewmodel.ExplorarViewModel

// ============================ HOME ============================

@Composable
fun BuscarScreen(nav: NavHostController, vm: ExplorarViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val recintos by vm.recintos.collectAsStateWithLifecycle()
    var verMapa by remember { mutableStateOf(false) }
    val resultados = vm.filtrar(recintos)

    Pantalla("Buscar recintos", onVolver = { nav.popBackStack() }, acciones = {
        IconButton(onClick = { verMapa = !verMapa }) {
            Icon(if (verMapa) Icons.Default.List else Icons.Default.Map, "Cambiar vista")
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = vm.busqueda, onValueChange = { vm.busqueda = it },
                placeholder = { Text("Nombre o comuna") }, singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = { if (vm.busqueda.isNotEmpty()) IconButton(onClick = { vm.busqueda = "" }) { Icon(Icons.Default.Close, "Borrar") } },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text("Tipo", style = MaterialTheme.typography.labelLarge)
            SelectorChips(TipoRecinto.entries, vm.filtroTipo, { it.etiqueta }, { vm.filtroTipo = it }, permitirNinguno = true)
            Text("Estado", style = MaterialTheme.typography.labelLarge)
            SelectorChips(EstadoRecinto.entries, vm.filtroEstado, { it.etiqueta }, { vm.filtroEstado = it }, permitirNinguno = true)
            Spacer(Modifier.height(8.dp))
            Text("${resultados.size} resultado(s)", style = MaterialTheme.typography.bodySmall)
            when {
                resultados.isEmpty() -> {
                    EstadoVacio(Icons.Default.Search, "Sin resultados", "Intenta limpiar los filtros")
                    OutlinedButton(onClick = vm::limpiarFiltros, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                        Text("Limpiar filtros")
                    }
                }
                verMapa -> MapaOsm(
                    GeoUtils.PLAZA_ARMAS_LAT, GeoUtils.PLAZA_ARMAS_LNG,
                    resultados.map { MarcadorMapa(it.id, it.latitud, it.longitud, it.nombre, it.estado.etiqueta, colorEstado(it.estado)) },
                    Modifier.fillMaxSize().padding(vertical = 8.dp).clip(RoundedCornerShape(16.dp)),
                    zoom = 12.0,
                    onMarcadorClick = { nav.navigate(Destinos.recinto(it)) }
                )
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
                    items(resultados, key = { it.id }) { r -> RecintoCard(r) { nav.navigate(Destinos.recinto(r.id)) } }
                }
            }
        }
    }
}
