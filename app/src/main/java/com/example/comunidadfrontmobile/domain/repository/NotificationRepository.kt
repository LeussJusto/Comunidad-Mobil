package com.example.comunidadfrontmobile.domain.repository

import com.example.comunidadfrontmobile.domain.model.Notification

interface NotificationRepository {
    suspend fun getMyNotifications(): Result<List<Notification>>
    suspend fun getUnreadCount(): Result<Int>
    suspend fun markAsRead(notificationId: String): Result<Boolean>
    suspend fun markAllAsRead(): Result<Boolean>
}
