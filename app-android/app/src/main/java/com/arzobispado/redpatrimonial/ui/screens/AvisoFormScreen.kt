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
fun AvisoFormScreen(nav: NavHostController, vm: EncargadoViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val recinto by vm.recinto.collectAsStateWithLifecycle()
    val opcionesHoras = listOf(2, 6, 12, 24, 72, 168)
    Pantalla("Levantar aviso", onVolver = { nav.popBackStack() }, mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("El aviso aparecerá de inmediato sobre el mapa y se retirará solo al vencer.", style = MaterialTheme.typography.bodyMedium)
            Text("Tipo de aviso", style = MaterialTheme.typography.labelLarge)
            SelectorChips(TipoAviso.entries, vm.avisoTipo, { it.etiqueta }, { if (it != null) vm.avisoTipo = it })
            CampoTexto(vm.avisoMensaje, { if (it.length <= 280) vm.avisoMensaje = it }, "Mensaje breve", lineas = 3)
            Text("${vm.avisoMensaje.length}/280", style = MaterialTheme.typography.labelSmall, modifier = Modifier.align(Alignment.End))
            Text("Vigencia", style = MaterialTheme.typography.labelLarge)
            SelectorChips(opcionesHoras, vm.avisoHoras, { if (it < 24) "$it h" else "${it / 24} día(s)" }, { if (it != null) vm.avisoHoras = it })
            Spacer(Modifier.height(12.dp))
            Button(onClick = { recinto?.let { r -> vm.crearAviso(r) { nav.popBackStack() } } }, enabled = !vm.procesando,
                modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Icon(Icons.Default.Announcement, null); Spacer(Modifier.width(8.dp)); Text("Publicar en el mapa")
            }
        }
    }
}
