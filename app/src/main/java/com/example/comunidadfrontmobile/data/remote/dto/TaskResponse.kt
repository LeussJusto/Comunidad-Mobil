package com.example.comunidadfrontmobile.data.remote.dto

data class TasksResponse(
    val success: Boolean,
    val data: List<TaskDto>,
    val message: String?
)

data class TaskDto(
    val id: String,
    val title: String,
    val description: String?,
    val status: String,
    val isEmergency: Boolean,
    val scheduledDate: String?,
    val location: String?,
    val notes: String?,
    val assignedTo: AssignedUserDto?,
    val createdAt: String,
    val updatedAt: String
)

data class AssignedUserDto(
    val id: String,
    val name: String,
    val code: String
)
