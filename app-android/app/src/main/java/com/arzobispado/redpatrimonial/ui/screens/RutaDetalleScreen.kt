@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.screens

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

/** Detalle de la ruta: mapa, paradas, tiempos y advertencias. */
@Composable
fun RutaDetalleScreen(nav: NavHostController, vm: RutaDetalleViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val ruta by vm.ruta.collectAsStateWithLifecycle()
    val progreso by vm.progreso.collectAsStateWithLifecycle()
    val fav by vm.esFavorito.collectAsStateWithLifecycle()
    val r = ruta

    Pantalla(r?.nombre ?: "Ruta", onVolver = { nav.popBackStack() }, mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado,
        acciones = {
            if (r != null) IconButton(onClick = { vm.alternarFavorito(r) }) {
                Icon(if (fav) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "Favorito")
            }
        }) { padding ->
        if (r == null) { EstadoVacio(Icons.Default.Directions, "Ruta no disponible", modifier = Modifier.padding(padding)); return@Pantalla }
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                MapaOsm(
                    r.paradas.firstOrNull()?.latitud ?: GeoUtils.PLAZA_ARMAS_LAT,
                    r.paradas.firstOrNull()?.longitud ?: GeoUtils.PLAZA_ARMAS_LNG,
                    r.paradas.map { MarcadorMapa(it.recintoId, it.latitud, it.longitud, "${it.orden}. ${it.recintoNombre}", color = colorEstado(it.estado)) },
                    Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(16.dp)),
                    zoom = if (r.medio == MedioTraslado.A_PIE) 15.0 else 12.0,
                    ruta = r.paradas.map { it.latitud to it.longitud },
                    onMarcadorClick = { nav.navigate(Destinos.recinto(it)) }
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Etiqueta(r.medio.etiqueta)
                    Etiqueta("Total ${GeoUtils.formatearDuracion(r.duracionEstimadaMin)}")
                    Etiqueta(GeoUtils.formatearDistancia(r.distanciaKm))
                }
                r.descripcion?.let { Text(it, Modifier.padding(top = 8.dp)) }
                Text("Incluye ${GeoUtils.MINUTOS_POR_PARADA} min de visita por parada", style = MaterialTheme.typography.bodySmall)
            }
            items(r.advertencias) { a ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Row(Modifier.padding(10.dp)) { Icon(Icons.Default.Warning, null); Spacer(Modifier.width(8.dp)); Text(a) }
                }
            }
            item { TituloSeccion("Paradas") }
            items(r.paradas, key = { it.recintoId }) { p ->
                val visitada = progreso?.visitadas?.contains(p.recintoId) == true
                ListItem(
                    headlineContent = { Text("${p.orden}. ${p.recintoNombre}") },
                    supportingContent = {
                        Text(if (p.orden == 1) "Inicio" else "+${p.minutosDesdeAnterior} min de traslado")
                    },
                    leadingContent = { Icon(if (visitada) Icons.Default.CheckCircle else Icons.Default.Place, null,
                        tint = if (visitada) ColorAbierto else colorEstado(p.estado)) },
                    trailingContent = { EstadoChip(p.estado) }
                )
            }
            item {
                Spacer(Modifier.height(8.dp))
                val enCurso = progreso?.enCurso == true
                Button(onClick = { vm.iniciar(); nav.navigate(Destinos.seguirRuta(r.id)) }, Modifier.fillMaxWidth().height(50.dp)) {
                    Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(8.dp))
                    Text(if (enCurso || (progreso?.visitadas?.isNotEmpty() == true)) "Retomar ruta" else "Iniciar ruta")
                }
            }
        }
    }
}
