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

/** CU-02: iniciar sesión según rol. */
@Composable
fun LoginScreen(
    onIngresar: (Rol) -> Unit,
    onRegistro: () -> Unit,
    vm: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    var verPassword by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(vm.mensaje) { vm.mensaje?.let { snackbar.showSnackbar(it); vm.mensajeMostrado() } }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))
            Icon(Icons.Default.AccountBalance, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(72.dp))
            Text("Red Patrimonial de Santiago", style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text("Descubre el patrimonio sagrado de la arquidiócesis",
                style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(32.dp))

            CampoTexto(vm.email, { vm.email = it }, "Correo", error = vm.errorEmail, icono = Icons.Default.Email,
                teclado = KeyboardOptions(keyboardType = KeyboardType.Email))
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = vm.password, onValueChange = { vm.password = it },
                label = { Text("Contraseña") }, singleLine = true,
                leadingIcon = { Icon(Icons.Default.Lock, null) },
                trailingIcon = {
                    IconButton(onClick = { verPassword = !verPassword }) {
                        Icon(if (verPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility, "Ver contraseña")
                    }
                },
                visualTransformation = if (verPassword) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                isError = vm.errorPassword != null,
                supportingText = vm.errorPassword?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = { vm.login(onIngresar) }, enabled = !vm.procesando, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                if (vm.procesando) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                else Text("Iniciar sesión")
            }
            TextButton(onClick = onRegistro) { Text("¿No tienes cuenta? Regístrate") }

            Spacer(Modifier.height(16.dp))
            // Accesos rápidos para la demo / defensa (datos ficticios)
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("Cuentas demo (clave Demo1234)", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(8.dp))
                    val cuentas = listOf("turista", "docente", "encargado", "guia", "admin")
                    FlowRowCuentas(cuentas) { vm.usarCuentaDemo("$it@demo.cl") }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRowCuentas(cuentas: List<String>, onClick: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        cuentas.forEach { c -> AssistChip(onClick = { onClick(c) }, label = { Text(c) }) }
    }
}
