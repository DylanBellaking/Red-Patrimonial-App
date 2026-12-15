@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.arzobispado.redpatrimonial.model.*
import com.arzobispado.redpatrimonial.navigation.Destinos
import com.arzobispado.redpatrimonial.ui.components.*
import com.arzobispado.redpatrimonial.ui.theme.colorEstado
import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.util.GeoUtils
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider
import com.arzobispado.redpatrimonial.viewmodel.ExplorarViewModel

// ============================ HOME ============================

@Composable
fun HomeScreen(
    nav: NavHostController,
    sincronizando: Boolean,
    onSincronizar: () -> Unit,
    vm: ExplorarViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val sesion by vm.sesion.collectAsStateWithLifecycle()
    val recintos by vm.recintos.collectAsStateWithLifecycle()
    val avisos by vm.avisos.collectAsStateWithLifecycle()
    val eventos by vm.eventos.collectAsStateWithLifecycle()
    val noLeidas by vm.noLeidas.collectAsStateWithLifecycle()
    val esDocente = sesion?.rol == Rol.DOCENTE

    Pantalla("Red Patrimonial", mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado, acciones = {
        IconButton(onClick = { nav.navigate(Destinos.NOVEDADES) }) {
            BadgedBox(badge = { if (avisos.size + noLeidas > 0) Badge { Text("${avisos.size + noLeidas}") } }) {
                Icon(Icons.Default.Notifications, "Novedades")
            }
        }
        IconButton(onClick = onSincronizar, enabled = !sincronizando) { Icon(Icons.Default.Sync, "Sincronizar") }
    }) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                BannerModoDemo(sesion?.modoDemo == true)
                if (sincronizando) LinearProgressIndicator(Modifier.fillMaxWidth())
                Text("Hola, ${sesion?.nombre?.substringBefore(" ") ?: ""}", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
                Text("¿Qué patrimonio quieres descubrir hoy?", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                OutlinedCard(onClick = { nav.navigate(Destinos.BUSCAR) }, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Search, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Buscar templos, museos, comunas...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item {
                TituloSeccion("Accesos rápidos")
                val accesos = buildList {
                    add(Triple("Mapa", Icons.Default.Map, Destinos.MAPA))
                    add(Triple("Cercanos", Icons.Default.Place, Destinos.CERCANOS))
                    add(Triple("Eventos", Icons.Default.Event, Destinos.EVENTOS))
                    add(Triple("Rutas", Icons.Default.Directions, Destinos.RUTAS))
                    add(Triple("Favoritos", Icons.Default.Favorite, Destinos.FAVORITOS))
                    if (esDocente) add(Triple("Planificar salida", Icons.Default.School, Destinos.PLANIFICAR))
                    else add(Triple("Crear ruta", Icons.Default.AddLocation, Destinos.crearRuta()))
                }
                accesos.chunked(3).forEach { fila ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                        fila.forEach { (t, i, r) -> Acceso(t, i, Modifier.weight(1f)) { nav.navigate(r) } }
                        repeat(3 - fila.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
            if (avisos.isNotEmpty()) {
                item { TituloSeccion("Avisos en la red") }
                items(avisos.take(3), key = { "a${it.id}" }) { a ->
                    AvisoCard(a, onClick = { nav.navigate(Destinos.recinto(a.recintoId)) })
                }
            }
            item {
                TituloSeccion("Próximos eventos") { TextButton(onClick = { nav.navigate(Destinos.EVENTOS) }) { Text("Ver todos") } }
            }
            items(eventos.take(3), key = { "e${it.id}" }) { e ->
                EventoCard(e) { nav.navigate(Destinos.evento(e.id)) }
            }
            item { TituloSeccion("Patrimonio fuera del centro") }
            item {
                // Visibilidad del patrimonio periférico (necesidad del socio formador)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(recintos.filter { it.comuna != "Santiago" }, key = { it.id }) { r ->
                        ElevatedCard(onClick = { nav.navigate(Destinos.recinto(r.id)) }, modifier = Modifier.width(200.dp)) {
                            ImagenRemota(r.imagenes.firstOrNull(), Modifier.fillMaxWidth().height(110.dp), r.nombre)
                            Column(Modifier.padding(10.dp)) {
                                Text(r.nombre, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                                Text(r.comuna ?: "", style = MaterialTheme.typography.bodySmall)
                                Spacer(Modifier.height(4.dp))
                                EstadoChip(r.estado)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Acceso(titulo: String, icono: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick, modifier = modifier.height(84.dp), shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(4.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icono, null)
            Spacer(Modifier.height(4.dp))
            Text(titulo, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, maxLines = 2)
        }
    }
}
