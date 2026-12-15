@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.arzobispado.redpatrimonial.model.*
import com.arzobispado.redpatrimonial.navigation.Destinos
import com.arzobispado.redpatrimonial.ui.components.*
import com.arzobispado.redpatrimonial.ui.components.VisitaCard
import com.arzobispado.redpatrimonial.ui.theme.colorEstado
import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider
import com.arzobispado.redpatrimonial.viewmodel.EncargadoViewModel
import com.arzobispado.redpatrimonial.viewmodel.EventoFormViewModel
import com.arzobispado.redpatrimonial.viewmodel.RecintoFormViewModel

// ============================ PANEL (CU-22 + accesos) ============================

@Composable
fun PublicacionesScreen(nav: NavHostController, vm: EncargadoViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val eventos by vm.eventos.collectAsStateWithLifecycle()
    val avisos by vm.avisos.collectAsStateWithLifecycle()
    var eliminarEvento by remember { mutableStateOf<Evento?>(null) }

    Pantalla("Mis publicaciones", mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado, fab = {
        FloatingActionButton(onClick = {
            if (vm.pestanaPublicaciones == 0) nav.navigate(Destinos.eventoForm()) else nav.navigate(Destinos.AVISO_FORM)
        }) { Icon(Icons.Default.Add, "Nueva publicación") }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = vm.pestanaPublicaciones) {
                Tab(vm.pestanaPublicaciones == 0, { vm.pestanaPublicaciones = 0 }, text = { Text("Eventos (${eventos.size})") })
                Tab(vm.pestanaPublicaciones == 1, { vm.pestanaPublicaciones = 1 }, text = { Text("Avisos (${avisos.size})") })
            }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (vm.pestanaPublicaciones == 0) {
                    if (eventos.isEmpty()) item { EstadoVacio(Icons.Default.Event, "Sin eventos publicados") }
                    items(eventos, key = { it.id }) { e ->
                        ElevatedCard(Modifier.fillMaxWidth()) {
                            ListItem(
                                headlineContent = { Text(e.titulo) },
                                supportingContent = {
                                    Text("${Fechas.fechaHoraLegible(e.fechaHora)} · ${e.tipo.etiqueta}" +
                                        if (e.oculto) " · OCULTO por moderación" else "")
                                },
                                trailingContent = {
                                    Row {
                                        IconButton(onClick = { nav.navigate(Destinos.eventoForm(e.id)) }) { Icon(Icons.Default.Edit, "Editar") }
                                        IconButton(onClick = { eliminarEvento = e }) { Icon(Icons.Default.Delete, "Eliminar") }
                                    }
                                }
                            )
                        }
                    }
                } else {
                    if (avisos.isEmpty()) item { EstadoVacio(Icons.Default.Announcement, "Sin avisos") }
                    items(avisos, key = { it.id }) { a ->
                        AvisoCard(a) { IconButton(onClick = { vm.eliminarAviso(a) }) { Icon(Icons.Default.Delete, "Eliminar") } }
                    }
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }
    eliminarEvento?.let { e ->
        val afectadas = vm.visitasAfectadas(e)
        DialogoConfirmar("Eliminar evento",
            if (afectadas > 0) "Hay $afectadas visita(s) agendada(s) ese día. Se notificará a los docentes. ¿Eliminar?"
            else "¿Eliminar \"${e.titulo}\"?", "Eliminar",
            onConfirmar = { vm.eliminarEvento(e); eliminarEvento = null }, onCancelar = { eliminarEvento = null })
    }
}
