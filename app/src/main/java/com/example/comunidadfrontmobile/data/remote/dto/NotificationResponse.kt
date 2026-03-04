package com.example.comunidadfrontmobile.data.remote.dto

import com.google.gson.annotations.SerializedName

data class NotificationResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("data")
    val data: List<NotificationDto>,
    @SerializedName("message")
    val message: String? = null
)

data class NotificationDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("type")
    val type: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("message")
    val message: String,
    @SerializedName("isRead")
    val isRead: Boolean,
    @SerializedName("metadata")
    val metadata: Map<String, Any>? = null,
    @SerializedName("createdAt")
    val createdAt: String
)

data class UnreadCountResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("data")
    val data: UnreadCountData
)

data class UnreadCountData(
    @SerializedName("count")
    val count: Int
)

data class MarkAsReadResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("message")
    val message: String
)
