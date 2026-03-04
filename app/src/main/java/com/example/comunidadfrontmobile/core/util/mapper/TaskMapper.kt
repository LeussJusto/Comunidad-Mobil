package com.example.comunidadfrontmobile.core.util.mapper

import com.example.comunidadfrontmobile.data.remote.dto.AssignedUserDto
import com.example.comunidadfrontmobile.data.remote.dto.TaskDto
import com.example.comunidadfrontmobile.domain.model.AssignedUser
import com.example.comunidadfrontmobile.domain.model.Task
import com.example.comunidadfrontmobile.domain.model.TaskStatus

fun TaskDto.toDomain(): Task {
    val taskStatus = if (this.isEmergency) {
        TaskStatus.EMERGENCY
    } else {
        TaskStatus.fromString(this.status)
    }
    
    val progress = when (taskStatus) {
        TaskStatus.PENDING -> 0
        TaskStatus.IN_PROGRESS -> 50
        TaskStatus.COMPLETED -> 100
        TaskStatus.EMERGENCY -> 0
    }
    
    return Task(
        id = this.id,
        title = this.title,
        description = this.description,
        status = taskStatus,
        isEmergency = this.isEmergency,
        scheduledDate = this.scheduledDate,
        location = this.location,
        notes = this.notes,
        assignedTo = this.assignedTo?.toDomain(),
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
        progress = progress
    )
}

fun AssignedUserDto.toDomain(): AssignedUser {
    return AssignedUser(
        id = this.id,
        name = this.name,
        code = this.code
    )
}
