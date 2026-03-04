package com.comunidad.mobile.presentation.ui.notifications

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.comunidad.mobile.databinding.ActivityNotificationsBinding
import com.comunidad.mobile.presentation.ui.notifications.adapter.NotificationItem
import com.comunidad.mobile.presentation.ui.notifications.adapter.NotificationsAdapter
import com.example.comunidadfrontmobile.data.repository.NotificationRepositoryImpl
import com.example.comunidadfrontmobile.domain.model.Notification
import com.example.comunidadfrontmobile.domain.usecase.notification.GetMyNotificationsUseCase
import com.example.comunidadfrontmobile.domain.usecase.notification.MarkAsReadUseCase
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class NotificationsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotificationsBinding
    private lateinit var notificationsAdapter: NotificationsAdapter
    private lateinit var getMyNotificationsUseCase: GetMyNotificationsUseCase
    private lateinit var markAsReadUseCase: MarkAsReadUseCase

    companion object {
        private const val TAG = "NotificationsActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar dependencias
        val notificationRepository = NotificationRepositoryImpl(this)
        getMyNotificationsUseCase = GetMyNotificationsUseCase(notificationRepository)
        markAsReadUseCase = MarkAsReadUseCase(notificationRepository)

        setupRecyclerView()
        setupListeners()
        loadNotifications()
    }

    private fun setupRecyclerView() {
        notificationsAdapter = NotificationsAdapter { notification ->
            // Click en notificación - marcar como leída
            markNotificationAsRead(notification)
        }

        binding.rvNotifications.apply {
            layoutManager = LinearLayoutManager(this@NotificationsActivity)
            adapter = notificationsAdapter
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun loadNotifications() {
        binding.progressBar.visibility = View.VISIBLE
        binding.rvNotifications.visibility = View.GONE
        binding.tvNoNotifications.visibility = View.GONE

        lifecycleScope.launch {
            val result = getMyNotificationsUseCase()

            binding.progressBar.visibility = View.GONE

            result.onSuccess { notifications ->
                Log.d(TAG, "Notificaciones cargadas: ${notifications.size}")
                
                if (notifications.isEmpty()) {
                    binding.tvNoNotifications.visibility = View.VISIBLE
                } else {
                    binding.rvNotifications.visibility = View.VISIBLE
                    displayNotifications(notifications)
                }
            }.onFailure { error ->
                Log.e(TAG, "Error al cargar notificaciones: ${error.message}")
                binding.tvNoNotifications.visibility = View.VISIBLE
                Toast.makeText(
                    this@NotificationsActivity,
                    "Error al cargar notificaciones: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun markNotificationAsRead(notification: Notification) {
        if (notification.isRead) return

        lifecycleScope.launch {
            val result = markAsReadUseCase(notification.id)
            
            result.onSuccess {
                Log.d(TAG, "Notificación ${notification.id} marcada como leída")
                // Actualizar la notificación localmente para cambio visual inmediato
                updateNotificationVisually(notification.id)
            }.onFailure { error ->
                Log.e(TAG, "Error al marcar notificación como leída: ${error.message}")
            }
        }
    }
    
    private fun updateNotificationVisually(notificationId: String) {
        // Obtener la lista actual y actualizar el item específico
        val currentList = notificationsAdapter.currentList.toMutableList()
        var updated = false
        
        for (i in currentList.indices) {
            val item = currentList[i]
            if (item is NotificationItem.NotificationData && item.notification.id == notificationId) {
                // Crear una copia de la notificación marcada como leída
                val updatedNotification = item.notification.copy(isRead = true)
                currentList[i] = NotificationItem.NotificationData(updatedNotification)
                updated = true
                break
            }
        }
        
        if (updated) {
            notificationsAdapter.submitList(currentList)
        }
    }

    private fun displayNotifications(notifications: List<Notification>) {
        val items = mutableListOf<NotificationItem>()
        
        // Separar notificaciones por fecha
        val todayNotifications = notifications.filter { isToday(it.date) }
        val olderNotifications = notifications.filter { !isToday(it.date) }

        // Agregar sección "Hoy"
        if (todayNotifications.isNotEmpty()) {
            items.add(NotificationItem.Header("Hoy"))
            todayNotifications.forEach { notification ->
                items.add(NotificationItem.NotificationData(notification))
            }
        }

        // Agregar sección "Anteriores"
        if (olderNotifications.isNotEmpty()) {
            items.add(NotificationItem.Header("Anteriores"))
            olderNotifications.forEach { notification ->
                items.add(NotificationItem.NotificationData(notification))
            }
        }

        notificationsAdapter.submitList(items)
    }

    private fun isToday(dateString: String): Boolean {
        try {
            // Si es solo hora (HH:mm), es de hoy
            if (dateString.contains(":") && !dateString.contains(" ")) {
                return true
            }
            
            val calendar = Calendar.getInstance()
            val today = calendar.get(Calendar.DAY_OF_YEAR)
            val todayYear = calendar.get(Calendar.YEAR)
            
            // Intentar parsear diferentes formatos
            val formats = listOf("dd MMM", "dd/MM/yyyy", "yyyy-MM-dd")
            for (format in formats) {
                try {
                    val sdf = SimpleDateFormat(format, Locale("es", "ES"))
                    val date = sdf.parse(dateString)
                    if (date != null) {
                        calendar.time = date
                        val notificationDay = calendar.get(Calendar.DAY_OF_YEAR)
                        val notificationYear = calendar.get(Calendar.YEAR)
                        return notificationDay == today && notificationYear == todayYear
                    }
                } catch (e: Exception) {
                    continue
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return false
    }
}
