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

/** CU-35: moderar publicaciones y avisos (ocultar / mostrar). */
@Composable
fun ModeracionScreen(nav: NavHostController, vm: AdminViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val eventos by vm.eventos.collectAsStateWithLifecycle()
    val avisos by vm.avisos.collectAsStateWithLifecycle()
    Pantalla("Moderación", mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = vm.pestanaModeracion) {
                Tab(vm.pestanaModeracion == 0, { vm.pestanaModeracion = 0 }, text = { Text("Eventos (${eventos.size})") })
                Tab(vm.pestanaModeracion == 1, { vm.pestanaModeracion = 1 }, text = { Text("Avisos (${avisos.size})") })
            }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (vm.pestanaModeracion == 0) {
                    items(eventos, key = { it.id }) { e ->
                        ElevatedCard(Modifier.fillMaxWidth()) {
                            ListItem(
                                headlineContent = { Text(e.titulo) },
                                supportingContent = { Text("${e.recintoNombre}\n${Fechas.fechaHoraLegible(e.fechaHora)}") },
                                overlineContent = { if (e.oculto) Text("OCULTO", color = MaterialTheme.colorScheme.error) },
                                trailingContent = {
                                    TextButton(onClick = { vm.moderarEvento(e) }) { Text(if (e.oculto) "Mostrar" else "Ocultar") }
                                }
                            )
                        }
                    }
                } else {
                    items(avisos, key = { it.id }) { a ->
                        AvisoCard(a) {
                            TextButton(onClick = { vm.moderarAviso(a) }) { Text(if (a.oculto) "Mostrar" else "Ocultar") }
                        }
                    }
                }
            }
        }
    }
}
