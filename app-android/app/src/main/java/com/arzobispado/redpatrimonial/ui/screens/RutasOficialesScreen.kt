@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.arzobispado.redpatrimonial.model.*
import com.arzobispado.redpatrimonial.navigation.Destinos
import com.arzobispado.redpatrimonial.ui.components.*
import com.arzobispado.redpatrimonial.ui.components.RutaCard
import com.arzobispado.redpatrimonial.ui.theme.colorEstado
import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.util.GeoUtils
import com.arzobispado.redpatrimonial.viewmodel.AdminViewModel
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider

/** CU-34: rutas patrimoniales oficiales (crear, editar, publicar, eliminar). */
@Composable
fun RutasOficialesScreen(nav: NavHostController, vm: AdminViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val rutas by vm.rutas.collectAsStateWithLifecycle()
    var eliminar by remember { mutableStateOf<Ruta?>(null) }
    Pantalla("Rutas oficiales", onVolver = { nav.popBackStack() }, mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado, fab = {
        ExtendedFloatingActionButton(onClick = { nav.navigate(Destinos.crearRuta(oficial = true)) },
            icon = { Icon(Icons.Default.Add, null) }, text = { Text("Nueva ruta") })
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (rutas.isEmpty()) item { EstadoVacio(Icons.Default.Directions, "Sin rutas oficiales") }
            items(rutas, key = { it.id }) { r ->
                RutaCard(r, onClick = { nav.navigate(Destinos.crearRuta(oficial = true, rutaId = r.id)) }, onEliminar = { eliminar = r }) {
                    IconButton(onClick = { vm.publicarRuta(r) }) {
                        Icon(if (r.publicada) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            if (r.publicada) "Despublicar" else "Publicar")
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }
    eliminar?.let { r ->
        DialogoConfirmar("Eliminar ruta", "¿Eliminar la ruta oficial \"${r.nombre}\"?", "Eliminar",
            onConfirmar = { vm.eliminarRuta(r); eliminar = null }, onCancelar = { eliminar = null })
    }
}
