package com.example.comunidadfrontmobile.data.repository

import android.content.Context
import com.example.comunidadfrontmobile.core.network.RetrofitClient
import com.example.comunidadfrontmobile.core.util.mapper.toDomain
import com.example.comunidadfrontmobile.data.remote.api.NotificationApiService
import com.example.comunidadfrontmobile.domain.model.Notification
import com.example.comunidadfrontmobile.domain.repository.NotificationRepository

class NotificationRepositoryImpl(
    private val context: Context
) : NotificationRepository {

    private val api = RetrofitClient.createAuthenticatedService<NotificationApiService>(context)

    override suspend fun getMyNotifications(): Result<List<Notification>> {
        return try {
            val response = api.getMyNotifications()
            if (response.isSuccessful && response.body() != null) {
                val notifications = response.body()!!.data.map { it.toDomain() }
                Result.success(notifications)
            } else {
                Result.failure(Exception("Error al obtener notificaciones: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUnreadCount(): Result<Int> {
        return try {
            val response = api.getUnreadCount()
            if (response.isSuccessful && response.body() != null) {
                val count = response.body()!!.data.count
                Result.success(count)
            } else {
                Result.failure(Exception("Error al obtener contador: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun markAsRead(notificationId: String): Result<Boolean> {
        return try {
            val response = api.markAsRead(notificationId)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Error al marcar como leída: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun markAllAsRead(): Result<Boolean> {
        return try {
            val response = api.markAllAsRead()
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Error al marcar todas como leídas: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
