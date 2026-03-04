package com.example.comunidadfrontmobile.data.remote.api

import com.example.comunidadfrontmobile.data.remote.dto.MarkAsReadResponse
import com.example.comunidadfrontmobile.data.remote.dto.NotificationResponse
import com.example.comunidadfrontmobile.data.remote.dto.UnreadCountResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path

interface NotificationApiService {
    
    @GET("notifications/my")
    suspend fun getMyNotifications(): Response<NotificationResponse>
    
    @GET("notifications/unread-count")
    suspend fun getUnreadCount(): Response<UnreadCountResponse>
    
    @PATCH("notifications/{id}/read")
    suspend fun markAsRead(@Path("id") notificationId: String): Response<MarkAsReadResponse>
    
    @PATCH("notifications/mark-all-read")
    suspend fun markAllAsRead(): Response<MarkAsReadResponse>
}
