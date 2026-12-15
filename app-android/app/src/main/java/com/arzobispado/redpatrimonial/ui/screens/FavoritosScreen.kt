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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.arzobispado.redpatrimonial.model.Rol
import com.arzobispado.redpatrimonial.model.TipoFavorito
import com.arzobispado.redpatrimonial.navigation.Destinos
import com.arzobispado.redpatrimonial.ui.components.*
import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider
import com.arzobispado.redpatrimonial.viewmodel.FavoritosViewModel
import com.arzobispado.redpatrimonial.viewmodel.PerfilViewModel

/** CU-14: mis favoritos (guardados en el teléfono mientras la app está abierta). */
@Composable
fun FavoritosScreen(nav: NavHostController, vm: FavoritosViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val favoritos by vm.favoritos.collectAsStateWithLifecycle()
    val lista = favoritos.filter { vm.filtro == null || it.tipo == vm.filtro }
    Pantalla("Mis favoritos", onVolver = { nav.popBackStack() }, mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(8.dp))
            SelectorChips(TipoFavorito.entries, vm.filtro, {
                when (it) { TipoFavorito.RECINTO -> "Recintos"; TipoFavorito.EVENTO -> "Eventos"; TipoFavorito.RUTA -> "Rutas" }
            }, { vm.filtro = it }, permitirNinguno = true)
            if (lista.isEmpty()) {
                EstadoVacio(Icons.Default.FavoriteBorder, "Aún no tienes favoritos", "Toca el corazón en una ficha, evento o ruta")
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
                items(lista, key = { "${it.tipo}-${it.refId}" }) { f ->
                    ElevatedCard(onClick = {
                        nav.navigate(when (f.tipo) {
                            TipoFavorito.RECINTO -> Destinos.recinto(f.refId)
                            TipoFavorito.EVENTO -> Destinos.evento(f.refId)
                            TipoFavorito.RUTA -> Destinos.ruta(f.refId)
                        })
                    }) {
                        ListItem(
                            headlineContent = { Text(f.titulo) },
                            supportingContent = { f.subtitulo?.let { Text(it) } },
                            leadingContent = {
                                Icon(when (f.tipo) {
                                    TipoFavorito.RECINTO -> Icons.Default.AccountBalance
                                    TipoFavorito.EVENTO -> Icons.Default.Event
                                    TipoFavorito.RUTA -> Icons.Default.Directions
                                }, null)
                            },
                            trailingContent = { IconButton(onClick = { vm.quitar(f) }) { Icon(Icons.Default.Delete, "Quitar") } }
                        )
                    }
                }
            }
        }
    }
}
