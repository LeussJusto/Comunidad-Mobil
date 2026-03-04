package com.example.comunidadfrontmobile.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "task_cache")
data class TaskCacheEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String?,
    val status: String,
    val statusDisplayName: String,
    val isEmergency: Boolean,
    val scheduledDate: String?,
    val location: String?,
    val notes: String?,
    val assignedToId: String?,
    val assignedToName: String?,
    val assignedToCode: String?,
    val createdById: String?,
    val createdByName: String?,
    val createdByCode: String?,
    val createdAt: String,
    val updatedAt: String,
    val progress: Int,
    val cachedAt: Long
)
