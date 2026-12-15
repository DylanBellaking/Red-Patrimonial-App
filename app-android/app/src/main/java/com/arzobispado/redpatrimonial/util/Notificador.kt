package com.arzobispado.redpatrimonial.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.arzobispado.redpatrimonial.MainActivity
import com.arzobispado.redpatrimonial.R
import com.arzobispado.redpatrimonial.model.Notificacion

/**
 * Recurso del teléfono: notificaciones del sistema (CU-15).
 * Muestra en la barra del teléfono las notificaciones nuevas que entregó el backend.
 */
class Notificador(private val context: Context) {

    companion object {
        const val CANAL = "novedades"
    }

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(CANAL, "Novedades de la Red Patrimonial", NotificationManager.IMPORTANCE_DEFAULT)
            canal.description = "Eventos y aperturas de tus favoritos, respuestas a visitas y recorridos asignados"
            context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(canal)
        }
    }

    private fun puedeNotificar(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun mostrar(lista: List<Notificacion>) {
        if (lista.isEmpty() || !puedeNotificar()) return
        val abrirApp = PendingIntent.getActivity(context, 0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val manager = NotificationManagerCompat.from(context)
        lista.take(5).forEach { n ->
            val notificacion = NotificationCompat.Builder(context, CANAL)
                .setSmallIcon(R.drawable.ic_marker)
                .setContentTitle(n.titulo)
                .setContentText(n.mensaje)
                .setStyle(NotificationCompat.BigTextStyle().bigText(n.mensaje))
                .setContentIntent(abrirApp)
                .setAutoCancel(true)
                .build()
            try {
                manager.notify(n.id.toInt(), notificacion)
            } catch (e: SecurityException) {
                return // el usuario quitó el permiso
            }
        }
    }
}
