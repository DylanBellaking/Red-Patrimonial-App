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
fun PanelEncargadoScreen(nav: NavHostController, vm: EncargadoViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val recinto by vm.recinto.collectAsStateWithLifecycle()
    val solicitudes by vm.solicitudes.collectAsStateWithLifecycle()
    val bloques by vm.bloques.collectAsStateWithLifecycle()
    val eventos by vm.eventos.collectAsStateWithLifecycle()
    val sesion by vm.sesion.collectAsStateWithLifecycle()
    var nuevoEstado by remember { mutableStateOf<EstadoRecinto?>(null) }
    val r = recinto

    Pantalla("Mi recinto", mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado) { padding ->
        if (r == null) {
            EstadoVacio(Icons.Default.AccountBalance, "Sin recinto asignado",
                "El Administrador de la Red debe asociar tu cuenta a un recinto", Modifier.padding(padding))
            return@Pantalla
        }
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                BannerModoDemo(sesion?.modoDemo == true)
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        ImagenRemota(r.imagenes.firstOrNull(), Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(r.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(r.direccion, style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = { nav.navigate(Destinos.recinto(r.id)) }, contentPadding = PaddingValues(0.dp)) {
                                Text("Ver como visitante")
                            }
                        }
                    }
                }
            }
            item {
                // CU-22: cambio de estado en tiempo real
                TituloSeccion("Estado en tiempo real")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EstadoRecinto.entries.forEach { e ->
                        val activo = r.estado == e
                        FilterChip(selected = activo, onClick = { if (!activo) nuevoEstado = e },
                            label = { Text(e.etiqueta) },
                            leadingIcon = { if (activo) Icon(Icons.Default.Check, null, tint = colorEstado(e)) })
                    }
                }
                Text("Última actualización: ${Fechas.fechaHoraLegible(r.actualizadoEn)}", style = MaterialTheme.typography.bodySmall)
            }
            item {
                TituloSeccion("Gestión")
                val pendientes = solicitudes.count { it.estado == EstadoVisita.PENDIENTE }
                val accesos = listOf(
                    Triple("Editar ficha", Icons.Default.Edit, Destinos.recintoForm(r.id)),
                    Triple("Apertura especial", Icons.Default.LockOpen, Destinos.APERTURA),
                    Triple("Publicar evento", Icons.Default.Event, Destinos.eventoForm()),
                    Triple("Levantar aviso", Icons.Default.Announcement, Destinos.AVISO_FORM),
                    Triple("Solicitudes ($pendientes)", Icons.Default.Assignment, Destinos.SOLICITUDES),
                    Triple("Guías", Icons.Default.Group, Destinos.GUIAS),
                )
                accesos.chunked(2).forEach { fila ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                        fila.forEach { (t, i, ruta) -> AccesoGestion(t, i, Modifier.weight(1f)) { nav.navigate(ruta) } }
                    }
                }
            }
            item { TituloSeccion("Aperturas especiales programadas") }
            if (bloques.isEmpty()) item { Text("No hay bloques especiales", style = MaterialTheme.typography.bodySmall) }
            items(bloques, key = { it.id }) { b ->
                ListItem(
                    headlineContent = { Text(Fechas.fechaLegible(b.fecha)) },
                    supportingContent = { Text("${Fechas.horaLegible(b.horaInicio)} a ${Fechas.horaLegible(b.horaFin)} ${b.observacion ?: ""}") },
                    leadingContent = { Icon(Icons.Default.LockOpen, null) },
                    trailingContent = { IconButton(onClick = { vm.eliminarBloque(b) }) { Icon(Icons.Default.Delete, "Eliminar") } }
                )
            }
            item { TituloSeccion("Próximos eventos (${eventos.count { Fechas.esFutura(it.fechaHora) }})") }
            items(eventos.filter { Fechas.esFutura(it.fechaHora) }.take(3), key = { "e${it.id}" }) { e ->
                EventoCard(e) { nav.navigate(Destinos.eventoForm(e.id)) }
            }
        }
    }
    nuevoEstado?.let { e ->
        DialogoConfirmar("Cambiar estado", "El recinto se mostrará como \"${e.etiqueta}\" para todos los usuarios.",
            onConfirmar = { r?.let { vm.cambiarEstado(it, e) }; nuevoEstado = null }, onCancelar = { nuevoEstado = null })
    }
}

@Composable
private fun AccesoGestion(titulo: String, icono: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = modifier) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text(titulo, style = MaterialTheme.typography.labelLarge)
        }
    }
}
