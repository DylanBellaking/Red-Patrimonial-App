@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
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
fun EventoFormScreen(nav: NavHostController, vm: EventoFormViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val context = LocalContext.current
    // Galería del teléfono: la imagen se sube al backend y queda su URL en el evento
    val elegirFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }?.let { vm.subirImagen(it, mime) }
        }
    }
    Pantalla(if (vm.esNuevo) "Nuevo evento" else "Editar evento", onVolver = { nav.popBackStack() },
        mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // Vista previa de la imagen del evento (por URL)
            Box(Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                if (!vm.imagen.isNullOrBlank()) ImagenRemota(vm.imagen, Modifier.fillMaxSize(), "Imagen del evento")
                else Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxSize()) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Image, null, Modifier.size(48.dp)) }
                }
            }
            CampoTexto(vm.imagen ?: "", { vm.imagen = it.ifBlank { null } }, "URL de la imagen (opcional)",
                icono = Icons.Default.Image)
            OutlinedButton(onClick = {
                elegirFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }, enabled = !vm.procesando, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.AddPhotoAlternate, null); Spacer(Modifier.width(8.dp)); Text("Subir imagen desde la galería")
            }
            CampoTexto(vm.titulo, { vm.titulo = it }, "Título", error = vm.errores["titulo"])
            Text("Tipo", style = MaterialTheme.typography.labelLarge)
            SelectorChips(TipoEvento.entries, vm.tipo, { it.etiqueta }, { if (it != null) vm.tipo = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoFecha(vm.fecha, { vm.fecha = it }, "Fecha", Modifier.weight(1.4f), error = vm.errores["fecha"])
                CampoHora(vm.hora, { vm.hora = it }, "Hora", Modifier.weight(1f))
            }
            CampoTexto(vm.descripcion, { vm.descripcion = it }, "Descripción", lineas = 4)
            Text("La ubicación del evento será la de tu recinto.", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(12.dp))
            Button(onClick = { vm.guardar { nav.popBackStack() } }, enabled = !vm.procesando,
                modifier = Modifier.fillMaxWidth().height(50.dp)) { Text(if (vm.esNuevo) "Publicar evento" else "Guardar cambios") }
        }
    }
}
