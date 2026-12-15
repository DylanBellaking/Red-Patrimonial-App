@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.arzobispado.redpatrimonial.model.MedioTraslado
import com.arzobispado.redpatrimonial.model.Rol
import com.arzobispado.redpatrimonial.model.Ruta
import com.arzobispado.redpatrimonial.navigation.Destinos
import com.arzobispado.redpatrimonial.ui.components.*
import com.arzobispado.redpatrimonial.ui.theme.ColorAbierto
import com.arzobispado.redpatrimonial.ui.theme.colorEstado
import com.arzobispado.redpatrimonial.util.GeoUtils
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider
import com.arzobispado.redpatrimonial.viewmodel.CrearRutaViewModel
import com.arzobispado.redpatrimonial.viewmodel.RutaDetalleViewModel
import com.arzobispado.redpatrimonial.viewmodel.RutasViewModel

@Composable
fun RutaCard(r: Ruta, onClick: () -> Unit, onEliminar: (() -> Unit)? = null, extra: @Composable RowScope.() -> Unit = {}) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Directions, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(r.nombre, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (r.oficial && !r.publicada) Etiqueta("Borrador")
                extra()
                if (onEliminar != null) IconButton(onClick = onEliminar) { Icon(Icons.Default.Delete, "Eliminar") }
            }
            r.descripcion?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            Spacer(Modifier.height(6.dp))
            Text("${r.paradas.size} paradas · ${GeoUtils.formatearDuracion(r.duracionEstimadaMin)} · ${GeoUtils.formatearDistancia(r.distanciaKm)} · ${r.medio.etiqueta}",
                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(r.paradas.joinToString(" → ") { it.recintoNombre }, style = MaterialTheme.typography.bodySmall, maxLines = 2)
        }
    }
}
