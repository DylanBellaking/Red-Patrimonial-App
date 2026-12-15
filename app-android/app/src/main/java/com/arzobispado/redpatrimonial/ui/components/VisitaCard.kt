@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.components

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

/** Tarjeta de visita reutilizada por Docente, Encargado y Guía. */
@Composable
fun VisitaCard(v: Visita, mostrarDocente: Boolean = false, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(v.recintoNombre, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Etiqueta(v.estado.etiqueta)
            }
            if (mostrarDocente) Text("${v.docenteNombre} · ${v.institucion ?: ""}", style = MaterialTheme.typography.bodySmall)
            Text("${Fechas.fechaHoraLegible(v.fechaHora)} · ${v.tamanoGrupo} personas", style = MaterialTheme.typography.bodyMedium)
            if (v.requiereGuia) Text("Guía: ${v.guiaNombre ?: "-"} (${v.estadoAsignacion.etiqueta})",
                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            v.motivoRechazo?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
        }
    }
}
