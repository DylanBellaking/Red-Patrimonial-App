@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.arzobispado.redpatrimonial.model.*
import com.arzobispado.redpatrimonial.ui.theme.colorEstado
import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.util.GeoUtils
import coil.compose.AsyncImage

/** Barra superior con botón volver opcional. */
@Composable
fun BarraSuperior(
    titulo: String,
    onVolver: (() -> Unit)? = null,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = { Text(titulo, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            if (onVolver != null) {
                IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            }
        },
        actions = acciones,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

/** Chip de color con el estado del recinto (Abierto / Cerrado / En celebración). */
@Composable
fun EstadoChip(estado: EstadoRecinto, modifier: Modifier = Modifier) {
    val color = colorEstado(estado)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.15f),
        contentColor = color
    ) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(color))
            Spacer(Modifier.width(6.dp))
            Text(estado.etiqueta, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Chip genérico de texto (estados de visita, tipo de evento, etc.). */
@Composable
fun Etiqueta(texto: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
        Text(texto, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun ImagenRemota(url: String?, modifier: Modifier = Modifier, descripcion: String? = null) {
    // Coil descarga y muestra la imagen desde una URL
    AsyncImage(
        model = url,
        contentDescription = descripcion,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

/** Tarjeta de recinto para listas (CU-06, CU-07). */
@Composable
fun RecintoCard(recinto: Recinto, distanciaKm: Double? = null, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ImagenRemota(
                recinto.imagenes.firstOrNull(),
                Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)),
                recinto.nombre
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(recinto.nombre, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    "${recinto.tipo.etiqueta} · ${recinto.comuna ?: ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EstadoChip(recinto.estado)
                    if (distanciaKm != null) {
                        Spacer(Modifier.width(8.dp))
                        Text(GeoUtils.formatearDistancia(distanciaKm), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

/** Tarjeta de evento (CU-11). */
@Composable
fun EventoCard(evento: Evento, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(iconoEvento(evento.tipo), null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(evento.titulo, style = MaterialTheme.typography.titleMedium)
                Text(evento.recintoNombre, style = MaterialTheme.typography.bodySmall)
                Text(Fechas.fechaHoraLegible(evento.fechaHora), style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary)
            }
            Etiqueta(evento.tipo.etiqueta)
        }
    }
}

fun iconoEvento(tipo: TipoEvento): ImageVector = when (tipo) {
    TipoEvento.CONCIERTO -> Icons.Default.MusicNote
    TipoEvento.EXPOSICION -> Icons.Default.Museum
    TipoEvento.LITURGIA -> Icons.Default.AccountBalance
    TipoEvento.CULTURAL -> Icons.Default.LocalActivity
}

/** Aviso destacado (CU-25). */
@Composable
fun AvisoCard(aviso: Aviso, onClick: (() -> Unit)? = null, acciones: @Composable RowScope.() -> Unit = {}) {
    val contenido: @Composable ColumnScope.() -> Unit = {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (aviso.tipo == TipoAviso.ALERTA || aviso.tipo == TipoAviso.CIERRE_EXCEPCIONAL) Icons.Default.Warning
                else Icons.Default.Announcement,
                null, tint = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("${aviso.tipo.etiqueta} · ${aviso.recintoNombre}", style = MaterialTheme.typography.labelMedium)
                Text(aviso.mensaje, style = MaterialTheme.typography.bodyMedium)
                Text("Vigente hasta ${Fechas.fechaHoraLegible(aviso.vigenteHasta)}", style = MaterialTheme.typography.bodySmall)
                if (aviso.oculto) Text("Oculto por moderación", color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelSmall)
            }
            acciones()
        }
    }
    val colores = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    if (onClick != null) Card(onClick = onClick, colors = colores, modifier = Modifier.fillMaxWidth(), content = contenido)
    else Card(colors = colores, modifier = Modifier.fillMaxWidth(), content = contenido)
}

@Composable
fun EstadoVacio(icono: ImageVector, titulo: String, detalle: String? = null, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icono, null, Modifier.size(56.dp), tint = MaterialTheme.colorScheme.outline)
        Spacer(Modifier.height(12.dp))
        Text(titulo, style = MaterialTheme.typography.titleMedium)
        if (detalle != null) Text(detalle, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun TituloSeccion(texto: String, modifier: Modifier = Modifier, accion: (@Composable () -> Unit)? = null) {
    Row(modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(texto, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        accion?.invoke()
    }
}

/** Fila de chips para elegir un valor de un enum (reemplaza dropdowns). */
@Composable
fun <T> SelectorChips(
    opciones: List<T>,
    seleccionado: T?,
    etiqueta: (T) -> String,
    onSeleccion: (T?) -> Unit,
    permitirNinguno: Boolean = false,
    modifier: Modifier = Modifier
) {
    LazyRow(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(opciones) { op ->
            FilterChip(
                selected = op == seleccionado,
                onClick = { onSeleccion(if (permitirNinguno && op == seleccionado) null else op) },
                label = { Text(etiqueta(op)) }
            )
        }
    }
}

/** Campo de texto con mensaje de error bajo el campo. */
@Composable
fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    lineas: Int = 1,
    teclado: androidx.compose.foundation.text.KeyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default,
    visual: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
    icono: ImageVector? = null
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = lineas == 1,
        minLines = lineas,
        keyboardOptions = teclado,
        visualTransformation = visual,
        leadingIcon = icono?.let { { Icon(it, null) } },
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun DialogoConfirmar(
    titulo: String,
    texto: String,
    confirmar: String = "Confirmar",
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = { Text(texto) },
        confirmButton = { TextButton(onClick = onConfirmar) { Text(confirmar) } },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}

/** Banner que indica modo demo / sin conexión. */
@Composable
fun BannerModoDemo(visible: Boolean) {
    if (!visible) return
    Surface(color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CloudOff, null, Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text("Modo demo: los cambios se guardan solo en este teléfono", style = MaterialTheme.typography.labelMedium)
        }
    }
}
