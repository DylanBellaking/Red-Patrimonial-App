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

/** CU-32: gestionar recintos (alta, edición, activar/desactivar). */
@Composable
fun GestionRecintosScreen(nav: NavHostController, vm: AdminViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val recintos by vm.recintos.collectAsStateWithLifecycle()
    var busqueda by remember { mutableStateOf("") }
    val lista = recintos.filter { busqueda.isBlank() || it.nombre.contains(busqueda, ignoreCase = true) }

    Pantalla("Recintos de la red", mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado, fab = {
        ExtendedFloatingActionButton(onClick = { nav.navigate(Destinos.recintoForm(-1)) },
            icon = { Icon(Icons.Default.Add, null) }, text = { Text("Nuevo recinto") })
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                OutlinedTextField(busqueda, { busqueda = it }, Modifier.fillMaxWidth(), placeholder = { Text("Buscar") },
                    leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true)
            }
            items(lista, key = { it.id }) { r ->
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(r.nombre, style = MaterialTheme.typography.titleMedium)
                                Text("${r.tipo.etiqueta} · ${r.comuna ?: ""} · (${r.latitud}, ${r.longitud})", style = MaterialTheme.typography.bodySmall)
                            }
                            EstadoChip(r.estado)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (r.activo) "Activo en la red" else "Desactivado", Modifier.weight(1f),
                                color = if (r.activo) colorEstado(EstadoRecinto.ABIERTO) else MaterialTheme.colorScheme.error)
                            Switch(checked = r.activo, onCheckedChange = { vm.cambiarActivo(r) })
                            IconButton(onClick = { nav.navigate(Destinos.recintoForm(r.id)) }) { Icon(Icons.Default.Edit, "Editar") }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}
