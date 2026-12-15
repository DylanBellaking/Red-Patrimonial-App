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

/** CU-11: cartelera de oferta cultural y litúrgica, con filtros y vista en mapa. */
@Composable
fun EventosScreen(nav: NavHostController, vm: EventosViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val eventos by vm.eventos.collectAsStateWithLifecycle()
    var verMapa by remember { mutableStateOf(false) }
    val lista = vm.filtrar(eventos)

    Pantalla("Eventos", acciones = {
        IconButton(onClick = { verMapa = !verMapa }) {
            Icon(if (verMapa) Icons.Default.List else Icons.Default.Map, "Cambiar vista")
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(8.dp))
            SelectorChips(TipoEvento.entries, vm.filtroTipo, { it.etiqueta }, { vm.filtroTipo = it }, permitirNinguno = true)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = vm.soloEstaSemana, onCheckedChange = { vm.soloEstaSemana = it })
                Spacer(Modifier.width(8.dp))
                Text("Solo los próximos 7 días")
            }
            when {
                lista.isEmpty() -> EstadoVacio(Icons.Default.EventBusy, "Sin eventos para este filtro")
                verMapa -> MapaOsm(
                    -33.45, -70.66,
                    lista.map { MarcadorMapa(it.id, it.latitud, it.longitud, it.titulo, it.recintoNombre, Burdeo) },
                    Modifier.fillMaxSize().padding(vertical = 8.dp).clip(RoundedCornerShape(16.dp)),
                    zoom = 11.0,
                    onMarcadorClick = { nav.navigate(Destinos.evento(it)) }
                )
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
                    items(lista, key = { it.id }) { e -> EventoCard(e) { nav.navigate(Destinos.evento(e.id)) } }
                }
            }
        }
    }
}
