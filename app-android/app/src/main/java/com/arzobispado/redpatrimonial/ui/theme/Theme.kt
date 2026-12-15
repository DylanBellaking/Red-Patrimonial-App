package com.arzobispado.redpatrimonial.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.arzobispado.redpatrimonial.model.EstadoRecinto

// Paleta inspirada en el patrimonio: burdeo, dorado y piedra
val Burdeo = Color(0xFF6D1B2B)
val BurdeoClaro = Color(0xFFFFD9DD)
val Dorado = Color(0xFFC9A227)
val DoradoClaro = Color(0xFFFFE08A)
val Piedra = Color(0xFFF5EFE8)

// Colores de estado (CU-05: marcadores según estado)
val ColorAbierto = Color(0xFF2E7D32)
val ColorCerrado = Color(0xFF9E9E9E)
val ColorCelebracion = Color(0xFF7B1FA2)

fun colorEstado(estado: EstadoRecinto): Color = when (estado) {
    EstadoRecinto.ABIERTO -> ColorAbierto
    EstadoRecinto.CERRADO -> ColorCerrado
    EstadoRecinto.EN_CELEBRACION -> ColorCelebracion
}

private val Claro = lightColorScheme(
    primary = Burdeo,
    onPrimary = Color.White,
    primaryContainer = BurdeoClaro,
    onPrimaryContainer = Color(0xFF3B0712),
    secondary = Dorado,
    onSecondary = Color(0xFF3A2E00),
    secondaryContainer = DoradoClaro,
    onSecondaryContainer = Color(0xFF241A00),
    background = Color(0xFFFFFBF7),
    surface = Color(0xFFFFFBF7),
    surfaceVariant = Piedra,
)

private val Oscuro = darkColorScheme(
    primary = Color(0xFFFFB2BC),
    onPrimary = Color(0xFF5A0B1C),
    primaryContainer = Color(0xFF7E2A3A),
    secondary = Color(0xFFE6C449),
    secondaryContainer = Color(0xFF574500),
)

@Composable
fun RedPatrimonialTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) Oscuro else Claro,
        typography = Typography(),
        content = content
    )
}
