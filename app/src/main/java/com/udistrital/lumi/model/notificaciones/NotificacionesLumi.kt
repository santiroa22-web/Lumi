package com.udistrital.lumi.model.notificaciones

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
import com.udistrital.lumi.MainActivity
import com.udistrital.lumi.R

/**
 * Notificaciones del sistema que Lumi envía al usuario (solicitudes de
 * acompañamiento, privacidad del historial, conversaciones y racha).
 */
object NotificacionesLumi {

    private const val CANAL_ID = "lumi_general"

    // Ids fijos por tipo: una notificación nueva del mismo tipo reemplaza a la anterior
    const val ID_SOLICITUD = 1001
    const val ID_AUTORIZACION = 1002
    const val ID_CONVERSACION = 1003
    const val ID_RACHA = 1004

    /** Crea el canal (Android 8+). Es seguro llamarlo varias veces. */
    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_ID,
                context.getString(R.string.notif_canal_nombre),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notif_canal_descripcion)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(canal)
        }
    }

    fun tienePermiso(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

    fun mostrar(context: Context, id: Int, titulo: String, texto: String) {
        if (!tienePermiso(context)) return
        crearCanal(context)

        val abrirApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setColor(0xFF1EBFA0.toInt())
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(abrirApp)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(id, notificacion)
        } catch (_: SecurityException) {
            // El usuario revocó el permiso entre la verificación y el envío
        }
    }

    // ---------- Notificaciones de la app ----------

    fun solicitudEnviada(context: Context, modalidad: String) = mostrar(
        context, ID_SOLICITUD,
        context.getString(R.string.notif_solicitud_titulo),
        context.getString(R.string.notif_solicitud_texto, modalidad)
    )

    fun autorizacionActualizada(context: Context, autorizado: Boolean) = mostrar(
        context, ID_AUTORIZACION,
        context.getString(R.string.notif_autorizacion_titulo),
        context.getString(
            if (autorizado) R.string.notif_autorizacion_otorgada else R.string.notif_autorizacion_revocada
        )
    )

    fun conversacionGuardada(context: Context) = mostrar(
        context, ID_CONVERSACION,
        context.getString(R.string.notif_conversacion_titulo),
        context.getString(R.string.notif_conversacion_texto)
    )

    fun rachaCompletada(context: Context, dias: Int) = mostrar(
        context, ID_RACHA,
        context.getString(R.string.notif_racha_titulo),
        context.resources.getQuantityString(R.plurals.notif_racha_texto, dias, dias)
    )

    fun conversacionExportada(context: Context) = mostrar(
        context, ID_CONVERSACION,
        context.getString(R.string.notif_exportada_titulo),
        context.getString(R.string.notif_exportada_texto)
    )
}
