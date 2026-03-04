package com.example.comunidadfrontmobile.core.util

import android.app.Activity
import android.content.Context
import android.util.Log
import com.example.comunidadfrontmobile.core.websocket.WebSocketManager
import com.example.comunidadfrontmobile.data.repository.NotificationRepositoryImpl
import com.example.comunidadfrontmobile.domain.usecase.notification.GetMyNotificationsUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference

/**
 * Clase para manejar la recepción y muestra de notificaciones mediante WebSocket
 * Usa Socket.IO para conexión en tiempo real con el backend
 */
class NotificationManager private constructor(private val context: Context) {
    
    private val webSocketManager = WebSocketManager.getInstance(context)
    private val notificationRepository = NotificationRepositoryImpl(context)
    private val getMyNotificationsUseCase = GetMyNotificationsUseCase(notificationRepository)
    
    private var currentActivityRef: WeakReference<Activity>? = null
    
    companion object {
        private const val TAG = "NotificationManager"
        
        @Volatile
        private var instance: NotificationManager? = null
        
        fun getInstance(context: Context): NotificationManager {
            return instance ?: synchronized(this) {
                instance ?: NotificationManager(context.applicationContext).also { instance = it }
            }
        }
    }
    
    /**
     * Iniciar conexión WebSocket y escuchar notificaciones
     */
    fun connect(activity: Activity? = null) {
        Log.d(TAG, "Conectando WebSocket para notificaciones en tiempo real")
        
        // Guardar referencia débil a la actividad actual
        activity?.let {
            currentActivityRef = WeakReference(it)
        }
        
        // Configurar listener de notificaciones
        webSocketManager.setNotificationListener { notificationData ->
            Log.d(TAG, "📬 Nueva notificación recibida vía WebSocket: ${notificationData.title}")
            
            // Obtener actividad actual
            val currentActivity = currentActivityRef?.get()
            
            CoroutineScope(Dispatchers.Main).launch {
                if (currentActivity != null && !currentActivity.isFinishing) {
                    // App en foreground - mostrar banner in-app
                    InAppNotificationHelper.showInAppNotification(
                        currentActivity,
                        notificationData.title,
                        notificationData.message
                    )
                } else {
                    // App en background - mostrar notificación push
                    NotificationHelper.showPushNotification(
                        context,
                        notificationData.id,
                        notificationData.title,
                        notificationData.message
                    )
                }
            }
        }
        
        // Conectar WebSocket
        webSocketManager.connect()
    }
    
    /**
     * Actualizar la actividad actual para notificaciones in-app
     */
    fun setCurrentActivity(activity: Activity?) {
        currentActivityRef = if (activity != null) {
            WeakReference(activity)
        } else {
            null
        }
        Log.d(TAG, "Actividad actual actualizada: ${activity?.javaClass?.simpleName}")
    }
    
    /**
     * Desconectar WebSocket
     */
    fun disconnect() {
        webSocketManager.removeNotificationListener()
        webSocketManager.disconnect()
        currentActivityRef = null
        Log.d(TAG, "WebSocket desconectado")
    }
    
    /**
     * Verificar si el WebSocket está conectado
     */
    fun isConnected(): Boolean {
        return webSocketManager.isConnected()
    }
    
    /**
     * Cargar notificaciones iniciales desde la API
     * (útil para sincronizar al iniciar la app)
     */
    suspend fun loadInitialNotifications(): Result<Int> {
        return try {
            val result = getMyNotificationsUseCase()
            result.map { notifications ->
                val unreadCount = notifications.count { !it.isRead }
                Log.d(TAG, "Notificaciones iniciales cargadas: ${notifications.size} (no leídas: $unreadCount)")
                unreadCount
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error al cargar notificaciones iniciales: ${e.message}")
            Result.failure(e)
        }
    }
}
