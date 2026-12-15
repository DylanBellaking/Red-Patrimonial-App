@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arzobispado.redpatrimonial.model.Rol
import com.arzobispado.redpatrimonial.ui.components.CampoTexto
import com.arzobispado.redpatrimonial.ui.components.Pantalla
import com.arzobispado.redpatrimonial.ui.theme.Burdeo
import com.arzobispado.redpatrimonial.ui.theme.Dorado
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider
import com.arzobispado.redpatrimonial.viewmodel.AuthViewModel

/** CU-01: registrarse (solo Turista o Docente; los demás roles los habilita el Admin). */
@Composable
fun RegistroScreen(
    onRegistrado: (Rol) -> Unit,
    onVolver: () -> Unit,
    vm: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    Pantalla("Crear cuenta", onVolver, vm.mensaje, vm::mensajeMostrado) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Tipo de perfil", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(Rol.TURISTA, Rol.DOCENTE).forEach { r ->
                    FilterChip(selected = vm.rol == r, onClick = { vm.rol = r }, label = { Text(r.etiqueta) },
                        leadingIcon = { Icon(if (r == Rol.TURISTA) Icons.Default.Explore else Icons.Default.School, null) })
                }
            }
            Text(
                if (vm.rol == Rol.TURISTA) "Explora recintos, eventos y rutas por tu cuenta."
                else "Planifica salidas pedagógicas y agenda visitas grupales.",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(8.dp))
            CampoTexto(vm.nombre, { vm.nombre = it }, "Nombre", error = vm.errores["nombre"], icono = Icons.Default.Person)
            CampoTexto(vm.emailRegistro, { vm.emailRegistro = it }, "Correo", error = vm.errores["email"],
                icono = Icons.Default.Email, teclado = KeyboardOptions(keyboardType = KeyboardType.Email))
            if (vm.rol == Rol.DOCENTE) {
                CampoTexto(vm.institucion, { vm.institucion = it }, "Colegio o institución",
                    error = vm.errores["institucion"], icono = Icons.Default.School)
            }
            CampoTexto(vm.passwordRegistro, { vm.passwordRegistro = it }, "Contraseña (mín. 6)",
                error = vm.errores["password"], icono = Icons.Default.Lock, visual = PasswordVisualTransformation(),
                teclado = KeyboardOptions(keyboardType = KeyboardType.Password))
            CampoTexto(vm.confirmar, { vm.confirmar = it }, "Repetir contraseña",
                error = vm.errores["confirmar"], icono = Icons.Default.Lock, visual = PasswordVisualTransformation(),
                teclado = KeyboardOptions(keyboardType = KeyboardType.Password))
            Text("Usa solo datos ficticios: esta es una app académica (Ley 19.628 / 21.719).",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Button(onClick = { vm.registrar(onRegistrado) }, enabled = !vm.procesando,
                modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Text(if (vm.procesando) "Creando..." else "Crear cuenta")
            }
        }
    }
}
