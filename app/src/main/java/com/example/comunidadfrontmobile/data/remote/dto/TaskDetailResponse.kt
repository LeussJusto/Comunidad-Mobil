package com.example.comunidadfrontmobile.data.remote.dto

data class TaskDetailResponse(
    val success: Boolean,
    val data: TaskDetailDto,
    val message: String?
)

data class TaskDetailDto(
    val id: String,
    val title: String,
    val description: String?,
    val status: String,
    val isEmergency: Boolean,
    val scheduledDate: String?,
    val location: String?,
    val notes: String?,
    val assignedTo: AssignedUserDto?,
    val createdBy: CreatedByDto?,
    val createdAt: String,
    val updatedAt: String
)

data class CreatedByDto(
    val id: String,
    val name: String,
    val code: String
)

data class EvidencesResponse(
    val success: Boolean,
    val data: List<EvidenceDto>,
    val message: String?
)

data class EvidenceDto(
    val id: String,
    val type: String,
    val category: String,
    val filePath: String,
    val description: String?,
    val amount: String?,
    val uploadedBy: UploadedByDto?,
    val createdAt: String
)

data class UploadedByDto(
    val id: String,
    val name: String
)

data class VouchersResponse(
    val success: Boolean,
    val data: VouchersDataDto,
    val message: String?
)

data class VouchersDataDto(
    val vouchers: List<VoucherDto>,
    val total: Int
)

data class VoucherDto(
    val id: String,
    val filePath: String,
    val uploadedBy: UploadedByDto?,
    val createdAt: String
)
