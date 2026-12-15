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

/** CU-33: gestionar encargados y roles. */
@Composable
fun UsuariosScreen(nav: NavHostController, vm: AdminViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val usuarios by vm.usuarios.collectAsStateWithLifecycle()
    val recintos by vm.recintos.collectAsStateWithLifecycle()
    var editando by remember { mutableStateOf<Usuario?>(null) }
    val lista = usuarios.filter { vm.filtroRol == null || it.rol == vm.filtroRol }

    Pantalla("Usuarios y roles", mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(8.dp))
            SelectorChips(Rol.entries, vm.filtroRol, { it.etiqueta }, { vm.filtroRol = it }, permitirNinguno = true)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
                items(lista, key = { it.id }) { u ->
                    ElevatedCard(onClick = { editando = u }, modifier = Modifier.fillMaxWidth()) {
                        ListItem(
                            headlineContent = { Text(u.nombre) },
                            supportingContent = { Text(u.email + (u.recintoNombre?.let { "\n$it" } ?: "")) },
                            leadingContent = { Icon(Icons.Default.AccountCircle, null) },
                            trailingContent = { Etiqueta(u.rol.etiqueta) }
                        )
                    }
                }
            }
        }
    }

    editando?.let { u ->
        var rol by remember(u) { mutableStateOf(u.rol) }
        var recintoId by remember(u) { mutableStateOf(u.recintoId) }
        AlertDialog(
            onDismissRequest = { editando = null },
            title = { Text("Rol de ${u.nombre}") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Rol.entries.forEach { r ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = rol == r, onClick = { rol = r }); Text(r.etiqueta)
                        }
                    }
                    if (rol == Rol.ENCARGADO || rol == Rol.GUIA) {
                        Text("Recinto asociado", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
                        recintos.forEach { rec ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = recintoId == rec.id, onClick = { recintoId = rec.id })
                                Text(rec.nombre, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.asignarRol(u, rol, recintos.firstOrNull { it.id == recintoId })
                    editando = null
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { editando = null }) { Text("Cancelar") } }
        )
    }
}
