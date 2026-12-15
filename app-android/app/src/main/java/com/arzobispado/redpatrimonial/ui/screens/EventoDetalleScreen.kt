@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.arzobispado.redpatrimonial.model.TipoEvento
import com.arzobispado.redpatrimonial.navigation.Destinos
import com.arzobispado.redpatrimonial.ui.components.*
import com.arzobispado.redpatrimonial.ui.theme.Burdeo
import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider
import com.arzobispado.redpatrimonial.viewmodel.EventoDetalleViewModel
import com.arzobispado.redpatrimonial.viewmodel.EventosViewModel

@Composable
fun EventoDetalleScreen(nav: NavHostController, vm: EventoDetalleViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val evento by vm.evento.collectAsStateWithLifecycle()
    val fav by vm.esFavorito.collectAsStateWithLifecycle()
    val e = evento
    Pantalla("Evento", onVolver = { nav.popBackStack() }, mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado,
        acciones = {
            if (e != null) IconButton(onClick = { vm.alternarFavorito(e) }) {
                Icon(if (fav) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "Favorito")
            }
        }) { padding ->
        if (e == null) {
            EstadoVacio(Icons.Default.EventBusy, "Evento no disponible", modifier = Modifier.padding(padding)); return@Pantalla
        }
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            ImagenRemota(e.imagenUrl, Modifier.fillMaxWidth().height(200.dp), e.titulo)
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Etiqueta(e.tipo.etiqueta)
                Text(e.titulo, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                ListItem(headlineContent = { Text(Fechas.fechaHoraLegible(e.fechaHora)) },
                    leadingContent = { Icon(Icons.Default.Schedule, null) })
                ListItem(headlineContent = { Text(e.recintoNombre) }, supportingContent = { Text("Ver ficha del recinto") },
                    leadingContent = { Icon(Icons.Default.Place, null) },
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)),
                    trailingContent = {
                        IconButton(onClick = { nav.navigate(Destinos.recinto(e.recintoId)) }) {
                            Icon(Icons.Default.ChevronRight, "Ir")
                        }
                    })
                Text(e.descripcion ?: "Sin descripción", style = MaterialTheme.typography.bodyMedium)
                MapaOsm(e.latitud, e.longitud,
                    listOf(MarcadorMapa(e.recintoId, e.latitud, e.longitud, e.recintoNombre, color = Burdeo)),
                    Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(16.dp)), zoom = 16.0)
            }
        }
    }
}
