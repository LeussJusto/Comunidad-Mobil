package com.example.comunidadfrontmobile.data.remote.dto

data class EventsResponse(
    val success: Boolean,
    val data: List<EventDto>,
    val message: String?
)

data class EventDto(
    val id: String,
    val title: String,
    val description: String,
    val type: String,
    val priority: String,
    val scheduledDate: String,
    val location: String?,
    val assignedTo: List<AssignedUserDto>,
    val createdBy: CreatedByDto?,
    val createdAt: String,
    val updatedAt: String
)
