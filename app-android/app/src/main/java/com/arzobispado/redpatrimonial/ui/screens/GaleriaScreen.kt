@file:OptIn(ExperimentalMaterial3Api::class)

package com.arzobispado.redpatrimonial.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.arzobispado.redpatrimonial.model.EstadoRecinto
import com.arzobispado.redpatrimonial.model.Rol
import com.arzobispado.redpatrimonial.navigation.Destinos
import com.arzobispado.redpatrimonial.ui.components.*
import com.arzobispado.redpatrimonial.util.Fechas
import com.arzobispado.redpatrimonial.viewmodel.AppViewModelProvider
import com.arzobispado.redpatrimonial.viewmodel.RecintoDetalleViewModel
import coil.compose.AsyncImage

/** CU-09: galería a pantalla completa con deslizamiento. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GaleriaScreen(nav: NavHostController, indiceInicial: Int, vm: RecintoDetalleViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val recinto by vm.recinto.collectAsStateWithLifecycle()
    val imagenes = recinto?.imagenes ?: emptyList()
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (imagenes.isNotEmpty()) {
            val pager = rememberPagerState(initialPage = indiceInicial.coerceIn(0, imagenes.lastIndex)) { imagenes.size }
            HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { pagina ->
                AsyncImage(model = imagenes[pagina], contentDescription = "Imagen ${pagina + 1}",
                    contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
            }
            Text("${pager.currentPage + 1} / ${imagenes.size}", color = Color.White,
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(24.dp))
        }
        IconButton(onClick = { nav.popBackStack() }, modifier = Modifier.statusBarsPadding().padding(8.dp)) {
            Icon(Icons.Default.Close, "Cerrar", tint = Color.White)
        }
    }
}
