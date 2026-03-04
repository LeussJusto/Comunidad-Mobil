package com.example.comunidadfrontmobile.core.util.mapper

import com.example.comunidadfrontmobile.data.remote.dto.NotificationDto
import com.example.comunidadfrontmobile.domain.model.Notification
import java.text.SimpleDateFormat
import java.util.*

fun NotificationDto.toDomain(): Notification {
    return Notification(
        id = this.id,
        title = this.title,
        message = this.message,
        date = formatDate(this.createdAt),
        isRead = this.isRead
    )
}

private fun formatDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        inputFormat.timeZone = TimeZone.getTimeZone("UTC")
        val date = inputFormat.parse(dateString)
        
        if (date != null) {
            val calendar = Calendar.getInstance()
            val today = calendar.get(Calendar.DAY_OF_YEAR)
            val todayYear = calendar.get(Calendar.YEAR)
            
            calendar.time = date
            val notificationDay = calendar.get(Calendar.DAY_OF_YEAR)
            val notificationYear = calendar.get(Calendar.YEAR)
            
            when {
                // Hoy - mostrar solo hora
                notificationDay == today && notificationYear == todayYear -> {
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
                }
                // Este año - mostrar día y mes
                notificationYear == todayYear -> {
                    SimpleDateFormat("dd MMM", Locale("es", "ES")).format(date)
                }
                // Años anteriores - mostrar día, mes y año
                else -> {
                    SimpleDateFormat("dd MMM yyyy", Locale("es", "ES")).format(date)
                }
            }
        } else {
            dateString
        }
    } catch (e: Exception) {
        dateString
    }
}
