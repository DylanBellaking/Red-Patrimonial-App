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

/** CU-13 rutas sugeridas + CU-14 mis rutas guardadas. */
@Composable
fun RutasScreen(nav: NavHostController, vm: RutasViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val oficiales by vm.oficiales.collectAsStateWithLifecycle()
    val personales by vm.personales.collectAsStateWithLifecycle()
    var eliminar by remember { mutableStateOf<Ruta?>(null) }

    Pantalla("Rutas patrimoniales", mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado, fab = {
        ExtendedFloatingActionButton(onClick = { nav.navigate(Destinos.crearRuta()) },
            icon = { Icon(Icons.Default.AddLocation, null) }, text = { Text("Trazar ruta") })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = vm.pestana) {
                Tab(vm.pestana == 0, { vm.pestana = 0 }, text = { Text("Sugeridas") })
                Tab(vm.pestana == 1, { vm.pestana = 1 }, text = { Text("Mis rutas (${personales.size})") })
            }
            val lista = if (vm.pestana == 0) oficiales else personales
            if (lista.isEmpty()) {
                EstadoVacio(Icons.Default.Directions,
                    if (vm.pestana == 0) "No hay rutas oficiales publicadas" else "Aún no guardas rutas",
                    if (vm.pestana == 1) "Usa \"Trazar ruta\" para armar la tuya" else null)
            }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(lista, key = { it.id }) { r ->
                    RutaCard(r, onClick = { nav.navigate(Destinos.ruta(r.id)) },
                        onEliminar = if (vm.pestana == 1) ({ eliminar = r }) else null)
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }
    eliminar?.let { r ->
        DialogoConfirmar("Eliminar ruta", "¿Eliminar \"${r.nombre}\"?", "Eliminar",
            onConfirmar = { vm.eliminar(r); eliminar = null }, onCancelar = { eliminar = null })
    }
}
