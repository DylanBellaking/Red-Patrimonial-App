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

/** CU-17 agendar visita, CU-18 solicitar guía, CU-20 modificar. */
@Composable
fun AgendarVisitaScreen(nav: NavHostController, vm: AgendarVisitaViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val recintos by vm.recintos.collectAsStateWithLifecycle()
    val bloques by vm.bloquesRecinto.collectAsStateWithLifecycle()
    val recinto = recintos.firstOrNull { it.id == vm.recintoId }
    var elegirRecinto by remember { mutableStateOf(false) }

    Pantalla(if (vm.esEdicion) "Modificar visita" else "Solicitar visita", onVolver = { nav.popBackStack() },
        mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            OutlinedCard(onClick = { if (!vm.esEdicion) elegirRecinto = true }, modifier = Modifier.fillMaxWidth()) {
                ListItem(
                    headlineContent = { Text(recinto?.nombre ?: "Seleccionar recinto") },
                    supportingContent = { Text(recinto?.horarioRegular ?: (vm.errores["recinto"] ?: "Toca para elegir")) },
                    leadingContent = { Icon(Icons.Default.AccountBalance, null) },
                    trailingContent = { recinto?.let { EstadoChip(it.estado) } }
                )
            }
            if (bloques.isNotEmpty()) {
                Text("Aperturas especiales:", style = MaterialTheme.typography.labelLarge)
                bloques.forEach { b ->
                    AssistChip(onClick = { vm.fecha = b.fecha; vm.hora = b.horaInicio.take(5) },
                        label = { Text("${Fechas.fechaLegible(b.fecha)} ${b.horaInicio.take(5)}-${b.horaFin.take(5)}") })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoFecha(vm.fecha, { vm.fecha = it }, "Fecha", Modifier.weight(1.4f), error = vm.errores["fecha"])
                CampoHora(vm.hora, { vm.hora = it }, "Hora", Modifier.weight(1f))
            }
            CampoTexto(vm.grupo, { vm.grupo = it.filter(Char::isDigit) }, "Tamaño del grupo", error = vm.errores["grupo"],
                teclado = KeyboardOptions(keyboardType = KeyboardType.Number))
            CampoTexto(vm.comentario, { vm.comentario = it }, "Comentarios (curso, necesidades de accesibilidad...)", lineas = 2)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = vm.requiereGuia, onCheckedChange = { vm.requiereGuia = it; if (it) vm.buscarGuias() })
                Spacer(Modifier.width(8.dp))
                Text("Requiere guía voluntario")
            }
            if (vm.requiereGuia) {
                OutlinedButton(onClick = vm::buscarGuias) { Text("Ver disponibilidad de guías") }
                vm.guiasDisponibles?.let { lista ->
                    if (lista.isEmpty()) {
                        Text("Sin guías disponibles para esa fecha. Puedes continuar sin guía o cambiar la fecha.",
                            color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    } else lista.forEach { g ->
                        ListItem(headlineContent = { Text(g.nombre) }, supportingContent = { Text("${g.idiomas ?: ""} · ${g.disponibilidad ?: ""}") },
                            leadingContent = { Icon(Icons.Default.Person, null) })
                    }
                }
                Text("El encargado del recinto asignará al guía.", style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick = { vm.enviar { nav.popBackStack() } }, enabled = !vm.procesando, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Icon(Icons.Default.Send, null); Spacer(Modifier.width(8.dp))
                Text(if (vm.esEdicion) "Guardar cambios" else "Enviar solicitud")
            }
        }
    }

    if (elegirRecinto) {
        ModalBottomSheet(onDismissRequest = { elegirRecinto = false }) {
            LazyColumn(Modifier.heightIn(max = 480.dp)) {
                items(recintos, key = { it.id }) { r ->
                    ListItem(headlineContent = { Text(r.nombre) }, supportingContent = { Text(r.horarioRegular ?: "") },
                        trailingContent = { EstadoChip(r.estado) },
                        modifier = Modifier.padding(horizontal = 8.dp),
                        leadingContent = { RadioButton(selected = r.id == vm.recintoId, onClick = { vm.seleccionarRecinto(r.id); elegirRecinto = false }) })
                }
            }
        }
    }
}
