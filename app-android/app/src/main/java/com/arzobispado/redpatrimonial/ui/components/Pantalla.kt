package com.arzobispado.redpatrimonial.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember

/** Estructura común de cada pantalla: barra superior, Snackbar para mensajes y FAB opcional. */
@Composable
fun Pantalla(
    titulo: String,
    onVolver: (() -> Unit)? = null,
    mensaje: String? = null,
    onMensajeMostrado: () -> Unit = {},
    acciones: @Composable RowScope.() -> Unit = {},
    fab: @Composable () -> Unit = {},
    contenido: @Composable (PaddingValues) -> Unit
) {
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(mensaje) {
        if (mensaje != null) {
            snackbar.showSnackbar(mensaje)
            onMensajeMostrado()
        }
    }
    Scaffold(
        topBar = { BarraSuperior(titulo, onVolver, acciones) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = fab,
        content = contenido
    )
}
