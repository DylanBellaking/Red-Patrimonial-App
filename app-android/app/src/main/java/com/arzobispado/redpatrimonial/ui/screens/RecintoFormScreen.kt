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
import com.arzobispado.redpatrimonial.util.PedirUbicacion
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider
import com.arzobispado.redpatrimonial.viewmodel.EncargadoViewModel
import com.arzobispado.redpatrimonial.viewmodel.EventoFormViewModel
import com.arzobispado.redpatrimonial.viewmodel.RecintoFormViewModel

// ============================ PANEL (CU-22 + accesos) ============================

@Composable
fun RecintoFormScreen(nav: NavHostController, vm: RecintoFormViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Galería del teléfono (no necesita permiso): la foto elegida se sube al backend
    val elegirFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }?.let { vm.subirFoto(it, mime) }
        }
    }
    var pedirGps by remember { mutableStateOf(false) }
    if (pedirGps) PedirUbicacion { c ->
        pedirGps = false
        if (c != null) vm.usarUbicacion(c.lat, c.lng)
    }
    Pantalla(if (vm.esNuevo) "Nuevo recinto" else "Editar ficha", onVolver = { nav.popBackStack() },
        mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            CampoTexto(vm.nombre, { vm.nombre = it }, "Nombre oficial", error = vm.errores["nombre"])
            Text("Tipo", style = MaterialTheme.typography.labelLarge)
            SelectorChips(TipoRecinto.entries, vm.tipo, { it.etiqueta }, { if (it != null) vm.tipo = it })
            CampoTexto(vm.direccion, { vm.direccion = it }, "Dirección", error = vm.errores["direccion"])
            CampoTexto(vm.comuna, { vm.comuna = it }, "Comuna")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoTexto(vm.latitud, { vm.latitud = it }, "Latitud", Modifier.weight(1f), error = vm.errores["latitud"],
                    teclado = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                CampoTexto(vm.longitud, { vm.longitud = it }, "Longitud", Modifier.weight(1f), error = vm.errores["longitud"],
                    teclado = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Coordenadas de prueba (ej: -33.4378, -70.6504)", style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f))
                TextButton(onClick = { pedirGps = true }) {
                    Icon(Icons.Default.MyLocation, null); Spacer(Modifier.width(4.dp)); Text("Usar GPS")
                }
            }
            CampoTexto(vm.horario, { vm.horario = it }, "Horario regular (ej: Lun a Sáb 09:00 - 18:00)")
            CampoTexto(vm.descripcion, { vm.descripcion = it }, "Descripción histórica", lineas = 5)
            CampoTexto(vm.imagenes, { vm.imagenes = it }, "URLs de imágenes (una por línea)", lineas = 3)
            if (vm.puedeSubirFotos) {
                OutlinedButton(onClick = {
                    elegirFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }, enabled = !vm.procesando, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.AddPhotoAlternate, null); Spacer(Modifier.width(8.dp)); Text("Subir foto desde la galería")
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick = { vm.guardar { nav.popBackStack() } }, enabled = !vm.procesando,
                modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Icon(Icons.Default.Save, null); Spacer(Modifier.width(8.dp)); Text("Guardar y publicar")
            }
        }
    }
}
