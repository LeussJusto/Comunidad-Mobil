package com.example.comunidadfrontmobile.domain.model

data class TaskDetail(
    val id: String,
    val title: String,
    val description: String?,
    val status: TaskStatus,
    val isEmergency: Boolean,
    val scheduledDate: String?,
    val location: String?,
    val notes: String?,
    val assignedTo: AssignedUser?,
    val createdBy: CreatedBy?,
    val createdAt: String,
    val updatedAt: String,
    val progress: Int = 0
)

data class CreatedBy(
    val id: String,
    val name: String,
    val code: String
)

data class Evidence(
    val id: String,
    val type: String,
    val category: String,
    val filePath: String,
    val description: String?,
    val amount: String?,
    val uploadedBy: UploadedBy?,
    val createdAt: String
)

data class UploadedBy(
    val id: String,
    val name: String
)

data class Voucher(
    val id: String,
    val filePath: String,
    val uploadedBy: UploadedBy?,
    val createdAt: String
)
