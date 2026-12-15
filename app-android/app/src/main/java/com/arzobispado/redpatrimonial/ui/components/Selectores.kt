@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.arzobispado.redpatrimonial.util.Fechas
import java.time.LocalDate
import java.time.ZoneOffset

/** Campo de solo lectura que abre un DatePicker. Valor en formato yyyy-MM-dd. */
@Composable
fun CampoFecha(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    soloFuturas: Boolean = true
) {
    var abierto by remember { mutableStateOf(false) }
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    LaunchedEffect(presionado) { if (presionado) abierto = true }

    OutlinedTextField(
        value = if (valor.isBlank()) "" else Fechas.fechaLegible(valor),
        onValueChange = {},
        readOnly = true,
        label = { Text(etiqueta) },
        leadingIcon = { Icon(Icons.Default.DateRange, null) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        interactionSource = interaccion,
        modifier = modifier.fillMaxWidth()
    )

    if (abierto) {
        val hoyUtc = LocalDate.now().atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = runCatching {
                LocalDate.parse(valor).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
            }.getOrNull(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = !soloFuturas || utcTimeMillis >= hoyUtc
            }
        )
        DatePickerDialog(
            onDismissRequest = { abierto = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let { onCambio(Fechas.millisAFecha(it)) }
                    abierto = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { abierto = false }) { Text("Cancelar") } }
        ) { DatePicker(state = estado) }
    }
}

/** Campo de solo lectura que abre un TimePicker. Valor en formato HH:mm. */
@Composable
fun CampoHora(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    error: String? = null
) {
    var abierto by remember { mutableStateOf(false) }
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    LaunchedEffect(presionado) { if (presionado) abierto = true }

    OutlinedTextField(
        value = valor,
        onValueChange = {},
        readOnly = true,
        label = { Text(etiqueta) },
        leadingIcon = { Icon(Icons.Default.AccessTime, null) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        interactionSource = interaccion,
        modifier = modifier.fillMaxWidth()
    )

    if (abierto) {
        val partes = valor.split(":")
        val estado = rememberTimePickerState(
            initialHour = partes.getOrNull(0)?.toIntOrNull() ?: 10,
            initialMinute = partes.getOrNull(1)?.toIntOrNull() ?: 0,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { abierto = false },
            title = { Text(etiqueta) },
            text = { TimePicker(state = estado) },
            confirmButton = {
                TextButton(onClick = {
                    onCambio(Fechas.horaTexto(estado.hour, estado.minute))
                    abierto = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { abierto = false }) { Text("Cancelar") } }
        )
    }
}
