package com.example.comunidadfrontmobile.core.util.mapper

import com.example.comunidadfrontmobile.data.remote.dto.EventDto
import com.example.comunidadfrontmobile.domain.model.Event
import com.example.comunidadfrontmobile.domain.model.EventPriority
import com.example.comunidadfrontmobile.domain.model.EventType

fun EventDto.toDomain(): Event {
    return Event(
        id = this.id,
        title = this.title,
        description = this.description,
        type = EventType.fromString(this.type),
        priority = EventPriority.fromString(this.priority),
        scheduledDate = this.scheduledDate,
        location = this.location,
        assignedTo = this.assignedTo.map { it.toDomain() },
        createdBy = this.createdBy?.toDomain(),
        createdAt = this.createdAt,
        updatedAt = this.updatedAt
    )
}
