@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.arzobispado.redpatrimonial.model.*
import com.arzobispado.redpatrimonial.navigation.Destinos
import com.arzobispado.redpatrimonial.ui.components.*
import com.arzobispado.redpatrimonial.ui.theme.Burdeo
import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider
import com.arzobispado.redpatrimonial.viewmodel.VisitaDetalleViewModel

/**
 * Detalle de visita con acciones según el rol de la sesión:
 * - Docente: modificar / cancelar (CU-20)
 * - Encargado: aceptar, rechazar con motivo o proponer horario (CU-27) y asignar guía (CU-29)
 * - Guía: confirmar o rechazar la asignación (CU-31)
 */
@Composable
fun VisitaDetalleScreen(nav: NavHostController, vm: VisitaDetalleViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val visita by vm.visita.collectAsStateWithLifecycle()
    val sesion by vm.sesion.collectAsStateWithLifecycle()
    var dialogoCancelar by remember { mutableStateOf(false) }
    var dialogoRechazar by remember { mutableStateOf(false) }
    var dialogoProponer by remember { mutableStateOf(false) }
    val v = visita
    val rol = sesion?.rol

    Pantalla("Detalle de visita", onVolver = { nav.popBackStack() }, mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado) { padding ->
        if (v == null) { EstadoVacio(Icons.Default.EventBusy, "Visita no encontrada", modifier = Modifier.padding(padding)); return@Pantalla }
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(v.recintoNombre, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Etiqueta(v.estado.etiqueta)
                if (v.requiereGuia) Etiqueta(v.estadoAsignacion.etiqueta)
            }
            ListItem(headlineContent = { Text(Fechas.fechaHoraLegible(v.fechaHora)) }, overlineContent = { Text("Fecha y hora") },
                leadingContent = { Icon(Icons.Default.Schedule, null) })
            ListItem(headlineContent = { Text("${v.tamanoGrupo} personas") }, overlineContent = { Text("Grupo") },
                leadingContent = { Icon(Icons.Default.Group, null) })
            ListItem(headlineContent = { Text(v.docenteNombre) }, supportingContent = { Text(v.institucion ?: "") },
                overlineContent = { Text("Docente") }, leadingContent = { Icon(Icons.Default.School, null) })
            if (v.requiereGuia) ListItem(headlineContent = { Text(v.guiaNombre ?: "Por asignar") },
                overlineContent = { Text("Guía voluntario") }, leadingContent = { Icon(Icons.Default.Person, null) })
            v.comentario?.let { ListItem(headlineContent = { Text(it) }, overlineContent = { Text("Comentarios") },
                leadingContent = { Icon(Icons.Default.Notes, null) }) }
            v.motivoRechazo?.let {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Text(it, Modifier.padding(12.dp))
                }
            }
            MapaOsm(v.latitud, v.longitud, listOf(MarcadorMapa(v.recintoId, v.latitud, v.longitud, v.recintoNombre, color = Burdeo)),
                Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(16.dp)), zoom = 16.0)
            Spacer(Modifier.height(8.dp))

            val vigente = v.estado == EstadoVisita.PENDIENTE || v.estado == EstadoVisita.ACEPTADA
            when (rol) {
                Rol.DOCENTE -> if (vigente) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { nav.navigate(Destinos.agendar(visitaId = v.id)) }, Modifier.weight(1f)) { Text("Modificar") }
                        Button(onClick = { dialogoCancelar = true }, Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text("Cancelar visita") }
                    }
                    Text("Los cambios se permiten hasta 24 h antes.", style = MaterialTheme.typography.bodySmall)
                } else if (v.estado == EstadoVisita.RECHAZADA) {
                    Button(onClick = { nav.navigate(Destinos.agendar(recintoId = v.recintoId)) }, Modifier.fillMaxWidth()) { Text("Reagendar") }
                }

                Rol.ENCARGADO, Rol.ADMIN -> {
                    if (v.estado == EstadoVisita.PENDIENTE) {
                        Text("Responder solicitud", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { vm.responder(v, true, null, null) }, Modifier.weight(1f)) { Text("Aceptar") }
                            OutlinedButton(onClick = { dialogoRechazar = true }, Modifier.weight(1f)) { Text("Rechazar") }
                        }
                        TextButton(onClick = { dialogoProponer = true }) { Text("Proponer otro horario") }
                    }
                    if (v.requiereGuia && vigente && v.estadoAsignacion != EstadoAsignacion.CONFIRMADA) {
                        Text("Asignar guía (CU-29)", style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(onClick = { vm.cargarGuias(v) }) { Text("Ver guías disponibles") }
                        vm.guias?.forEach { g ->
                            ListItem(headlineContent = { Text(g.nombre) }, supportingContent = { Text(g.disponibilidad ?: "") },
                                trailingContent = { Button(onClick = { vm.asignar(v, g) }) { Text("Asignar") } })
                        }
                    }
                }

                Rol.GUIA -> if (v.estadoAsignacion == EstadoAsignacion.PENDIENTE_CONFIRMACION) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.confirmar(v, true) }, Modifier.weight(1f)) { Text("Confirmar") }
                        OutlinedButton(onClick = { vm.confirmar(v, false) }, Modifier.weight(1f)) { Text("Rechazar") }
                    }
                }

                else -> Unit
            }
            Spacer(Modifier.height(16.dp))
        }

        if (dialogoCancelar) DialogoConfirmar("Cancelar visita", "Se notificará al encargado y al guía. ¿Continuar?", "Sí, cancelar",
            onConfirmar = { vm.cancelar(v); dialogoCancelar = false }, onCancelar = { dialogoCancelar = false })

        if (dialogoRechazar) {
            var motivo by remember { mutableStateOf("") }
            AlertDialog(onDismissRequest = { dialogoRechazar = false }, title = { Text("Motivo del rechazo") },
                text = { CampoTexto(motivo, { motivo = it }, "Motivo", lineas = 2) },
                confirmButton = { TextButton(onClick = { vm.responder(v, false, motivo, null); dialogoRechazar = false }) { Text("Rechazar") } },
                dismissButton = { TextButton(onClick = { dialogoRechazar = false }) { Text("Cancelar") } })
        }

        if (dialogoProponer) {
            var fecha by remember { mutableStateOf("") }
            var hora by remember { mutableStateOf("") }
            AlertDialog(onDismissRequest = { dialogoProponer = false }, title = { Text("Proponer horario") },
                text = {
                    Column {
                        CampoFecha(fecha, { fecha = it }, "Fecha")
                        CampoHora(hora, { hora = it }, "Hora")
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        Fechas.unir(fecha, hora)?.let { vm.responder(v, false, null, it) }
                        dialogoProponer = false
                    }) { Text("Enviar") }
                },
                dismissButton = { TextButton(onClick = { dialogoProponer = false }) { Text("Cancelar") } })
        }
    }
}
