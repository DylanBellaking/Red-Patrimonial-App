@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.arzobispado.redpatrimonial.model.EstadoRecinto
import com.arzobispado.redpatrimonial.model.Rol
import com.arzobispado.redpatrimonial.navigation.Destinos
import com.arzobispado.redpatrimonial.ui.components.*
import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider
import com.arzobispado.redpatrimonial.viewmodel.RecintoDetalleViewModel
import coil.compose.AsyncImage

/** CU-08 Ficha patrimonial + CU-10 disponibilidad horaria + accesos a galería, eventos y "Cómo llegar". */
@Composable
fun FichaRecintoScreen(nav: NavHostController, vm: RecintoDetalleViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val recinto by vm.recinto.collectAsStateWithLifecycle()
    val bloques by vm.bloques.collectAsStateWithLifecycle()
    val eventos by vm.eventos.collectAsStateWithLifecycle()
    val avisos by vm.avisos.collectAsStateWithLifecycle()
    val esFavorito by vm.esFavorito.collectAsStateWithLifecycle()
    val sesion by vm.sesion.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val r = recinto
    Pantalla(r?.nombre ?: "Ficha", onVolver = { nav.popBackStack() }, mensaje = vm.mensaje,
        onMensajeMostrado = vm::mensajeMostrado, acciones = {
            if (r != null) IconButton(onClick = { vm.alternarFavorito(r) }) {
                Icon(if (esFavorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "Favorito")
            }
        }) { padding ->
        if (r == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Pantalla
        }
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            ImagenRemota(r.imagenes.firstOrNull(), Modifier.fillMaxWidth().height(220.dp), r.nombre)
            Column(Modifier.padding(16.dp)) {
                Text(r.nombre, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("${r.tipo.etiqueta} · ${r.direccion}, ${r.comuna ?: ""}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                EstadoChip(r.estado)

                avisos.filter { !it.oculto && Fechas.esFutura(it.vigenteHasta) }.forEach {
                    Spacer(Modifier.height(8.dp)); AvisoCard(it)
                }

                // Acciones principales
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        // "Cómo llegar": abre la app de mapas del teléfono con el destino
                        val uri = Uri.parse("geo:${r.latitud},${r.longitud}?q=${r.latitud},${r.longitud}(${Uri.encode(r.nombre)})")
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                    }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Directions, null); Spacer(Modifier.width(4.dp)); Text("Cómo llegar")
                    }
                    OutlinedButton(onClick = { nav.navigate(Destinos.crearRuta(recintoId = r.id)) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.AddLocation, null); Spacer(Modifier.width(4.dp)); Text("A mi ruta")
                    }
                }
                if (sesion?.rol == Rol.DOCENTE) {
                    FilledTonalButton(onClick = { nav.navigate(Destinos.agendar(recintoId = r.id)) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Group, null); Spacer(Modifier.width(4.dp)); Text("Solicitar visita grupal")
                    }
                }

                // CU-10 Disponibilidad horaria
                TituloSeccion("Horarios")
                ListItem(
                    headlineContent = { Text("Horario regular") },
                    supportingContent = { Text(r.horarioRegular ?: "Sin información") },
                    leadingContent = { Icon(Icons.Default.Schedule, null) }
                )
                if (r.estado == EstadoRecinto.CERRADO && bloques.isEmpty()) {
                    Text("Cerrado sin aperturas especiales. Próximo horario regular: ${r.horarioRegular ?: "por confirmar"}",
                        style = MaterialTheme.typography.bodySmall)
                }
                bloques.forEach { b ->
                    ListItem(
                        headlineContent = { Text("Apertura especial · ${Fechas.fechaLegible(b.fecha)}") },
                        supportingContent = { Text("${Fechas.horaLegible(b.horaInicio)} a ${Fechas.horaLegible(b.horaFin)}  ${b.observacion ?: ""}") },
                        leadingContent = { Icon(Icons.Default.LockOpen, null, tint = MaterialTheme.colorScheme.primary) }
                    )
                }

                // Historia
                TituloSeccion("Historia")
                Text(r.descripcionHistorica ?: "Contenido en preparación.", style = MaterialTheme.typography.bodyMedium)

                // CU-09 Galería
                TituloSeccion("Galería")
                if (r.imagenes.isEmpty()) Text("Galería en preparación")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(r.imagenes) { i, url ->
                        ImagenRemota(url, Modifier.size(120.dp, 90.dp).clip(RoundedCornerShape(12.dp))
                            .clickable { nav.navigate(Destinos.galeria(r.id, i)) }, "Foto ${i + 1}")
                    }
                }

                // Eventos del recinto
                TituloSeccion("Eventos")
                val proximos = eventos.filter { !it.oculto && Fechas.esFutura(it.fechaHora) }
                if (proximos.isEmpty()) Text("No hay eventos programados")
                proximos.forEach { e ->
                    EventoCard(e) { nav.navigate(Destinos.evento(e.id)) }
                    Spacer(Modifier.height(8.dp))
                }

                // Ubicación
                TituloSeccion("Ubicación")
                MapaOsm(r.latitud, r.longitud,
                    listOf(MarcadorMapa(r.id, r.latitud, r.longitud, r.nombre, color = com.arzobispado.redpatrimonial.ui.theme.colorEstado(r.estado))),
                    Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(16.dp)), zoom = 16.0)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
