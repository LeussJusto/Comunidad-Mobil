package com.example.comunidadfrontmobile.core.websocket

import android.content.Context
import android.util.Log
import com.example.comunidadfrontmobile.core.util.TokenManager
import io.socket.client.IO
import io.socket.client.Socket
import io.socket.emitter.Emitter
import org.json.JSONObject
import java.net.URISyntaxException

class WebSocketManager private constructor(private val context: Context) {
    
    private var socket: Socket? = null
    private val tokenManager = TokenManager(context)
    private var notificationListener: ((NotificationData) -> Unit)? = null
    
    companion object {
        private const val TAG = "WebSocketManager"
        private const val SOCKET_URL = "http://192.168.18.12:3000" // Mismo servidor que Retrofit
        
        @Volatile
        private var instance: WebSocketManager? = null
        
        fun getInstance(context: Context): WebSocketManager {
            return instance ?: synchronized(this) {
                instance ?: WebSocketManager(context.applicationContext).also { instance = it }
            }
        }
    }
    
    fun connect() {
        if (socket?.connected() == true) {
            Log.d(TAG, "Socket ya está conectado")
            return
        }
        
        val token = tokenManager.getToken()
        if (token == null) {
            Log.e(TAG, "No hay token disponible para conectar WebSocket")
            return
        }
        
        try {
            val options = IO.Options().apply {
                auth = mapOf("token" to token)
                reconnection = true
                reconnectionDelay = 1000
                reconnectionDelayMax = 5000
                reconnectionAttempts = Int.MAX_VALUE
                transports = arrayOf("websocket", "polling")
            }
            
            socket = IO.socket(SOCKET_URL, options)
            
            setupEventListeners()
            
            socket?.connect()
            Log.d(TAG, "Iniciando conexión WebSocket...")
            
        } catch (e: URISyntaxException) {
            Log.e(TAG, "Error en URI del WebSocket: ${e.message}")
        } catch (e: Exception) {
            Log.e(TAG, "Error al conectar WebSocket: ${e.message}")
        }
    }
    
    private fun setupEventListeners() {
        socket?.apply {
            // Conexión exitosa
            on(Socket.EVENT_CONNECT, onConnect)
            
            // Error de conexión
            on(Socket.EVENT_CONNECT_ERROR, onConnectError)
            
            // Desconexión
            on(Socket.EVENT_DISCONNECT, onDisconnect)
            
            // Confirmación de conexión desde el servidor
            on("connected", onConnectedConfirmation)
            
            // Escuchar notificaciones
            on("notification", onNotification)
            
            // Respuesta a ping
            on("pong", onPong)
        }
    }
    
    private val onConnect = Emitter.Listener {
        Log.d(TAG, "✅ WebSocket conectado")
        // Enviar ping inicial para mantener la conexión
        sendPing()
    }
    
    private val onConnectError = Emitter.Listener { args ->
        Log.e(TAG, "❌ Error de conexión WebSocket: ${args.getOrNull(0)}")
    }
    
    private val onDisconnect = Emitter.Listener { args ->
        Log.d(TAG, "🔌 WebSocket desconectado: ${args.getOrNull(0)}")
    }
    
    private val onConnectedConfirmation = Emitter.Listener { args ->
        try {
            val data = args[0] as JSONObject
            val userId = data.optString("userId")
            val socketId = data.optString("socketId")
            val message = data.optString("message")
            
            Log.d(TAG, "🎉 Confirmación del servidor: $message")
            Log.d(TAG, "   UserId: $userId, SocketId: $socketId")
        } catch (e: Exception) {
            Log.e(TAG, "Error al procesar confirmación: ${e.message}")
        }
    }
    
    private val onNotification = Emitter.Listener { args ->
        try {
            val data = args[0] as JSONObject
            
            val notification = NotificationData(
                id = data.optString("id"),
                type = data.optString("type"),
                title = data.optString("title"),
                message = data.optString("message"),
                metadata = data.optJSONObject("metadata")?.toString(),
                createdAt = data.optString("createdAt")
            )
            
            Log.d(TAG, "📬 Notificación recibida: ${notification.title}")
            
            // Notificar al listener
            notificationListener?.invoke(notification)
            
        } catch (e: Exception) {
            Log.e(TAG, "Error al procesar notificación: ${e.message}")
        }
    }
    
    private val onPong = Emitter.Listener {
        Log.d(TAG, "🏓 Pong recibido del servidor")
    }
    
    fun setNotificationListener(listener: (NotificationData) -> Unit) {
        this.notificationListener = listener
    }
    
    fun removeNotificationListener() {
        this.notificationListener = null
    }
    
    private fun sendPing() {
        socket?.emit("ping")
    }
    
    fun disconnect() {
        socket?.apply {
            off() // Remover todos los listeners
            disconnect()
            close()
        }
        socket = null
        Log.d(TAG, "WebSocket desconectado y limpiado")
    }
    
    fun isConnected(): Boolean {
        return socket?.connected() == true
    }
    
    // Emitir evento personalizado (para futuros usos)
    fun emit(event: String, data: Any) {
        if (socket?.connected() == true) {
            socket?.emit(event, data)
            Log.d(TAG, "Evento emitido: $event")
        } else {
            Log.w(TAG, "No se puede emitir $event: Socket no conectado")
        }
    }
}

data class NotificationData(
    val id: String,
    val type: String,
    val title: String,
    val message: String,
    val metadata: String?,
    val createdAt: String
)
