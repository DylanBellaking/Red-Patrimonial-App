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

/** Pantalla de carga mientras se cargan los datos de prueba. */
@Composable
fun SplashScreen(listo: Boolean, onListo: () -> Unit) {
    LaunchedEffect(listo) { if (listo) onListo() }
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Burdeo, Color(0xFF3B0712)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.AccountBalance, null, tint = Dorado, modifier = Modifier.size(96.dp))
            Spacer(Modifier.height(16.dp))
            Text("Red Patrimonial", style = MaterialTheme.typography.headlineMedium, color = Color.White,
                fontWeight = FontWeight.Bold)
            Text("de Santiago", style = MaterialTheme.typography.titleMedium, color = Dorado)
            Spacer(Modifier.height(32.dp))
            CircularProgressIndicator(color = Dorado)
        }
    }
}
