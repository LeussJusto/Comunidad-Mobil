package com.example.comunidadfrontmobile.core.util.mapper

import com.example.comunidadfrontmobile.data.remote.dto.*
import com.example.comunidadfrontmobile.domain.model.*

fun TaskDetailDto.toDomain(): TaskDetail {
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
    
    return TaskDetail(
        id = this.id,
        title = this.title,
        description = this.description,
        status = taskStatus,
        isEmergency = this.isEmergency,
        scheduledDate = this.scheduledDate,
        location = this.location,
        notes = this.notes,
        assignedTo = this.assignedTo?.toDomain(),
        createdBy = this.createdBy?.toDomain(),
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
        progress = progress
    )
}

fun CreatedByDto.toDomain(): CreatedBy {
    return CreatedBy(
        id = this.id,
        name = this.name,
        code = this.code
    )
}

fun EvidenceDto.toDomain(): Evidence {
    return Evidence(
        id = this.id,
        type = this.type,
        category = this.category,
        filePath = this.filePath,
        description = this.description,
        amount = this.amount,
        uploadedBy = this.uploadedBy?.toUploadedBy(),
        createdAt = this.createdAt
    )
}

fun UploadedByDto.toUploadedBy(): UploadedBy {
    return UploadedBy(
        id = this.id,
        name = this.name
    )
}

fun VoucherDto.toDomain(): Voucher {
    return Voucher(
        id = this.id,
        filePath = this.filePath,
        uploadedBy = this.uploadedBy?.toUploadedBy(),
        createdAt = this.createdAt
    )
}
