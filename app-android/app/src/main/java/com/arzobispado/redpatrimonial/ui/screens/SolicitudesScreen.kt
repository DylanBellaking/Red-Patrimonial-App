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
fun SolicitudesScreen(nav: NavHostController, vm: EncargadoViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val solicitudes by vm.solicitudes.collectAsStateWithLifecycle()
    val lista = solicitudes.filter { vm.filtroSolicitudes == null || it.estado == vm.filtroSolicitudes }
    Pantalla("Solicitudes de visita") { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(8.dp))
            SelectorChips(EstadoVisita.entries, vm.filtroSolicitudes, { e ->
                "${e.etiqueta} (${solicitudes.count { it.estado == e }})"
            }, { vm.filtroSolicitudes = it }, permitirNinguno = true)
            if (lista.isEmpty()) EstadoVacio(Icons.Default.Inbox, "No hay solicitudes")
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
                items(lista, key = { it.id }) { v -> VisitaCard(v, mostrarDocente = true) { nav.navigate(Destinos.visita(v.id)) } }
            }
        }
    }
}
