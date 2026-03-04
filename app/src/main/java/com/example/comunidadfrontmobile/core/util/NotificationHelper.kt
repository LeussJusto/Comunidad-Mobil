package com.example.comunidadfrontmobile.core.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.comunidad.mobile.R
import com.comunidad.mobile.presentation.ui.notifications.NotificationsActivity

object NotificationHelper {
    
    private const val CHANNEL_ID = "comunidad_notifications"
    private const val CHANNEL_NAME = "Notificaciones de Comunidad"
    private const val CHANNEL_DESCRIPTION = "Notificaciones importantes de la comunidad"
    
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                enableLights(true)
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    fun showPushNotification(
        context: Context,
        notificationId: String,
        title: String,
        message: String
    ) {
        // Convertir UUID a Int para el sistema de notificaciones de Android
        val androidNotificationId = notificationId.hashCode()
        // Crear intent para abrir NotificationsActivity al hacer clic
        val intent = Intent(context, NotificationsActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_bell)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        
        try {
            NotificationManagerCompat.from(context).notify(androidNotificationId, notification)
        } catch (e: SecurityException) {
            // Si no hay permisos, ignorar
            e.printStackTrace()
        }
    }
}
