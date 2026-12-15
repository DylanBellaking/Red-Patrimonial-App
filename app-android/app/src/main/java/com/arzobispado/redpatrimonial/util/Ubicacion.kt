package com.arzobispado.redpatrimonial.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * Recurso del teléfono: GPS (CU-05, CU-06).
 * Usa el LocationManager de Android (no necesita Google Play Services ni API key).
 */
object Ubicacion {

    /** Si la posición está a más de esta distancia de Santiago se usa Plaza de Armas. */
    const val MAX_KM_DESDE_SANTIAGO = 60.0

    fun tienePermiso(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    /** Última posición conocida o, si no hay, una lectura nueva (máximo 8 segundos). */
    @SuppressLint("MissingPermission")
    suspend fun obtener(context: Context): Coordenada? {
        if (!tienePermiso(context)) return null
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val proveedores = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { runCatching { lm.isProviderEnabled(it) }.getOrDefault(false) }
        if (proveedores.isEmpty()) return null

        val ultima = proveedores.mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.time }
        if (ultima != null) return Coordenada(ultima.latitude, ultima.longitude)

        val nueva: Location? = withTimeoutOrNull(8_000) {
            suspendCancellableCoroutine { cont ->
                val cancelar = android.os.CancellationSignal()
                cont.invokeOnCancellation { cancelar.cancel() }
                LocationManagerCompat.getCurrentLocation(lm, proveedores.first(), cancelar,
                    ContextCompat.getMainExecutor(context)) { loc: Location? -> if (cont.isActive) cont.resume(loc) }
            }
        }
        return nueva?.let { Coordenada(it.latitude, it.longitude) }
    }
}

/**
 * Pide el permiso de ubicación (si falta) y entrega la posición del GPS.
 * onUbicacion(null) = sin permiso o sin señal: la pantalla usa Plaza de Armas.
 */
@Composable
fun PedirUbicacion(onUbicacion: (Coordenada?) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permisos ->
        if (permisos.values.any { it }) scope.launch { onUbicacion(Ubicacion.obtener(context)) }
        else onUbicacion(null)
    }
    LaunchedEffect(Unit) {
        if (Ubicacion.tienePermiso(context)) onUbicacion(Ubicacion.obtener(context))
        else launcher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }
}
