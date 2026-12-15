package com.arzobispado.redpatrimonial.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arzobispado.redpatrimonial.data.local.SeedData
import com.arzobispado.redpatrimonial.model.EstadoRecinto
import com.arzobispado.redpatrimonial.ui.theme.RedPatrimonialTheme
import com.arzobispado.redpatrimonial.ui.screens.SplashScreen
import com.arzobispado.redpatrimonial.ui.components.*

/**
 * Vistas previas para ver la interfaz SIN ejecutar la app.
 * Abrir este archivo y elegir la vista "Split" o "Design" (arriba a la derecha).
 * Usan los datos de prueba de SeedData, sin ViewModels.
 */

@Preview(showBackground = true, name = "Splash")
@Composable
fun PreviewSplash() {
    RedPatrimonialTheme { SplashScreen(listo = false, onListo = {}) }
}

@Preview(showBackground = true, name = "Estados del recinto")
@Composable
fun PreviewEstados() {
    RedPatrimonialTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EstadoRecinto.entries.forEach { EstadoChip(it) }
        }
    }
}

@Preview(showBackground = true, name = "Tarjetas de recintos")
@Composable
fun PreviewRecintos() {
    RedPatrimonialTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SeedData.recintos.take(3).forEach { RecintoCard(it, distanciaKm = 0.8) {} }
        }
    }
}

@Preview(showBackground = true, name = "Eventos y avisos")
@Composable
fun PreviewEventosYAvisos() {
    RedPatrimonialTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SeedData.eventos().take(2).forEach { EventoCard(it) {} }
            SeedData.avisos().forEach { AvisoCard(it) }
        }
    }
}

@Preview(showBackground = true, name = "Estado vacío")
@Composable
fun PreviewVacio() {
    RedPatrimonialTheme {
        EstadoVacio(Icons.Default.Search, "Sin resultados", "Intenta limpiar los filtros")
    }
}
