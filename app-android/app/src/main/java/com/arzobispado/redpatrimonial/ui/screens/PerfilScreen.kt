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

/** CU-03: perfil, preferencias y cierre de sesión. */
@Composable
fun PerfilScreen(
    nav: NavHostController,
    onSincronizar: () -> Unit,
    onCerrarSesion: () -> Unit,
    vm: PerfilViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val sesion by vm.sesion.collectAsStateWithLifecycle()
    var confirmarSalida by remember { mutableStateOf(false) }
    val s = sesion ?: return

    Pantalla("Mi perfil", mensaje = vm.mensaje, onMensajeMostrado = vm::mensajeMostrado) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
            BannerModoDemo(s.modoDemo)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 12.dp)) {
                Icon(Icons.Default.AccountCircle, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(s.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(s.email, style = MaterialTheme.typography.bodyMedium)
                    Etiqueta(s.rol.etiqueta)
                }
            }
            s.institucion?.let { ListItem(headlineContent = { Text(it) }, overlineContent = { Text("Institución") },
                leadingContent = { Icon(Icons.Default.School, null) }) }
            s.recintoNombre?.let { ListItem(headlineContent = { Text(it) }, overlineContent = { Text("Recinto asignado") },
                leadingContent = { Icon(Icons.Default.AccountBalance, null) }) }

            if (vm.editando) {
                CampoTexto(vm.nombre, { vm.nombre = it }, "Nombre")
                if (s.rol == Rol.DOCENTE) CampoTexto(vm.institucion, { vm.institucion = it }, "Institución")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Recibir notificaciones", Modifier.weight(1f))
                    Switch(checked = vm.notificaciones, onCheckedChange = { vm.notificaciones = it })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { vm.editando = false }, Modifier.weight(1f)) { Text("Cancelar") }
                    Button(onClick = vm::guardar, Modifier.weight(1f), enabled = !vm.procesando) { Text("Guardar") }
                }
            } else {
                OutlinedButton(onClick = { vm.empezarEdicion(s) }, Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Edit, null); Spacer(Modifier.width(8.dp)); Text("Editar perfil")
                }
                ListItem(
                    headlineContent = { Text("Notificaciones de eventos y aperturas") },
                    supportingContent = { Text("Avisos de recintos favoritos y cercanos") },
                    leadingContent = { Icon(Icons.Default.Notifications, null) },
                    trailingContent = { Switch(checked = s.notificaciones, onCheckedChange = { vm.cambiarNotificaciones(s, it) }) }
                )
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            if (s.rol == Rol.TURISTA || s.rol == Rol.DOCENTE) {
                ListItem(headlineContent = { Text("Mis favoritos") }, leadingContent = { Icon(Icons.Default.Favorite, null) },
                    modifier = Modifier.fillMaxWidth(), trailingContent = {
                        IconButton(onClick = { nav.navigate(Destinos.FAVORITOS) }) { Icon(Icons.Default.ChevronRight, "Abrir") }
                    })
            }
            ListItem(headlineContent = { Text("Novedades") }, leadingContent = { Icon(Icons.Default.Announcement, null) },
                trailingContent = { IconButton(onClick = { nav.navigate(Destinos.NOVEDADES) }) { Icon(Icons.Default.ChevronRight, "Abrir") } })
            ListItem(
                headlineContent = { Text("Sincronizar con la plataforma central") },
                supportingContent = { Text("Última: ${s.ultimaSincronizacion?.let { Fechas.fechaHoraLegible(it) } ?: "nunca"}") },
                leadingContent = { Icon(Icons.Default.Sync, null) },
                trailingContent = { IconButton(onClick = onSincronizar) { Icon(Icons.Default.Refresh, "Sincronizar") } }
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = { confirmarSalida = true }, Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                Icon(Icons.Default.ExitToApp, null); Spacer(Modifier.width(8.dp)); Text("Cerrar sesión")
            }
            Spacer(Modifier.height(8.dp))
            Text("App académica DSY1105 · datos 100% ficticios", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
    if (confirmarSalida) {
        DialogoConfirmar("Cerrar sesión", "¿Deseas salir de tu cuenta?", "Salir",
            onConfirmar = { confirmarSalida = false; onCerrarSesion() }, onCancelar = { confirmarSalida = false })
    }
}
