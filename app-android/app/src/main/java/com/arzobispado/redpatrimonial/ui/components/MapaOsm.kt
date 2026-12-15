package com.arzobispado.redpatrimonial.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.arzobispado.redpatrimonial.R
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

/** Un punto a dibujar en el mapa. */
data class MarcadorMapa(
    val id: Long,
    val lat: Double,
    val lng: Double,
    val titulo: String,
    val subtitulo: String? = null,
    val color: Color
)

/**
 * Mapa OpenStreetMap (osmdroid) dentro de Compose.
 * No necesita API key, ideal para el MVP académico.
 */
@Composable
fun MapaOsm(
    centroLat: Double,
    centroLng: Double,
    marcadores: List<MarcadorMapa>,
    modifier: Modifier = Modifier,
    zoom: Double = 15.0,
    ruta: List<Pair<Double, Double>> = emptyList(),
    onMarcadorClick: (Long) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(zoom)
            controller.setCenter(GeoPoint(centroLat, centroLng))
        }
    }

    // El MapView necesita seguir el ciclo de vida de la pantalla
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    // Re-centrar cuando cambia el centro
    LaunchedEffect(centroLat, centroLng) {
        mapView.controller.animateTo(GeoPoint(centroLat, centroLng))
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { map ->
            map.overlays.clear()

            if (ruta.size >= 2) {
                val linea = Polyline(map).apply {
                    setPoints(ruta.map { GeoPoint(it.first, it.second) })
                    outlinePaint.color = AndroidColor.parseColor("#6D1B2B")
                    outlinePaint.strokeWidth = 10f
                }
                map.overlays.add(linea)
            }

            marcadores.forEach { m ->
                val marker = Marker(map).apply {
                    position = GeoPoint(m.lat, m.lng)
                    title = m.titulo
                    snippet = m.subtitulo
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    icon = ContextCompat.getDrawable(context, R.drawable.ic_marker)?.mutate()?.apply {
                        setTint(m.color.toArgb())
                    }
                    setOnMarkerClickListener { _, _ ->
                        onMarcadorClick(m.id)
                        true
                    }
                }
                map.overlays.add(marker)
            }

            map.invalidate()
        }
    )
}
