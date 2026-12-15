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
fun AperturaEspecialScreen(nav: NavHostController, vm: EncargadoViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val recinto by vm.recinto.collectAsStateWithLifecycle()
    Pantalla("Apertura especial", onVolver = { nav.popBackStack() }, mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Programa un bloque en que el recinto abrirá de forma especial. Se notificará a los interesados.",
                style = MaterialTheme.typography.bodyMedium)
            CampoFecha(vm.bloqueFecha, { vm.bloqueFecha = it }, "Fecha")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoHora(vm.bloqueInicio, { vm.bloqueInicio = it }, "Inicio", Modifier.weight(1f))
                CampoHora(vm.bloqueFin, { vm.bloqueFin = it }, "Término", Modifier.weight(1f))
            }
            CampoTexto(vm.bloqueObs, { vm.bloqueObs = it }, "Observaciones", lineas = 2)
            Spacer(Modifier.height(12.dp))
            Button(onClick = { recinto?.let { r -> vm.crearBloque(r) { nav.popBackStack() } } }, enabled = !vm.procesando,
                modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Publicar apertura") }
        }
    }
}
