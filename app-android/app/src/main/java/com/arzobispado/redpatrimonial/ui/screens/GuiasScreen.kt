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
fun GuiasScreen(nav: NavHostController, vm: EncargadoViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val guias by vm.guias.collectAsStateWithLifecycle()
    val recinto by vm.recinto.collectAsStateWithLifecycle()
    var editando by remember { mutableStateOf<Guia?>(null) }

    Pantalla("Guías voluntarios", onVolver = { nav.popBackStack() }, mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado,
        fab = {
            FloatingActionButton(onClick = { recinto?.let { editando = Guia(recintoId = it.id) } }) { Icon(Icons.Default.PersonAdd, "Agregar guía") }
        }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Text("Datos simulados. Un guía sin horario queda inactivo.", style = MaterialTheme.typography.bodySmall) }
            if (guias.isEmpty()) item { EstadoVacio(Icons.Default.Group, "Sin guías registrados") }
            items(guias, key = { it.id }) { g ->
                ElevatedCard(onClick = { editando = g }, modifier = Modifier.fillMaxWidth()) {
                    ListItem(
                        headlineContent = { Text(g.nombre) },
                        supportingContent = { Text("${g.idiomas ?: ""}\n${g.disponibilidad?.ifBlank { "Sin horario" } ?: "Sin horario"}") },
                        leadingContent = { Icon(Icons.Default.Person, null) },
                        trailingContent = { Etiqueta(if (g.activo) "Activo" else "Inactivo") }
                    )
                }
            }
        }
    }

    editando?.let { g ->
        var nombre by remember(g) { mutableStateOf(g.nombre) }
        var idiomas by remember(g) { mutableStateOf(g.idiomas ?: "") }
        var disponibilidad by remember(g) { mutableStateOf(g.disponibilidad ?: "") }
        var activo by remember(g) { mutableStateOf(g.activo) }
        AlertDialog(
            onDismissRequest = { editando = null },
            title = { Text(if (g.id == 0L) "Nuevo guía" else "Editar guía") },
            text = {
                Column {
                    CampoTexto(nombre, { nombre = it }, "Nombre (ficticio)")
                    CampoTexto(idiomas, { idiomas = it }, "Idiomas")
                    CampoTexto(disponibilidad, { disponibilidad = it }, "Disponibilidad (ej: Sáb 10:00 - 14:00)")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = activo, onCheckedChange = { activo = it }); Spacer(Modifier.width(8.dp)); Text("Activo")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.guardarGuia(g.copy(nombre = nombre.trim(), idiomas = idiomas.ifBlank { null },
                        disponibilidad = disponibilidad.trim(), activo = activo))
                    editando = null
                }) { Text("Guardar") }
            },
            dismissButton = {
                Row {
                    if (g.id != 0L) TextButton(onClick = { vm.eliminarGuia(g); editando = null }) { Text("Eliminar") }
                    TextButton(onClick = { editando = null }) { Text("Cancelar") }
                }
            }
        )
    }
}
