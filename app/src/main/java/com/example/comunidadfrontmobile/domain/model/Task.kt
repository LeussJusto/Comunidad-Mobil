package com.example.comunidadfrontmobile.domain.model

data class Task(
    val id: String,
    val title: String,
    val description: String?,
    val status: TaskStatus,
    val isEmergency: Boolean,
    val scheduledDate: String?,
    val location: String?,
    val notes: String?,
    val assignedTo: AssignedUser?,
    val createdAt: String,
    val updatedAt: String,
    val progress: Int = 0 // Calculado basado en el status
)

data class AssignedUser(
    val id: String,
    val name: String,
    val code: String
)

enum class TaskStatus(val displayName: String) {
    PENDING("Pendiente"),
    IN_PROGRESS("En Progreso"),
    COMPLETED("Completada"),
    EMERGENCY("EMERGENCIA");
    
    companion object {
        fun fromString(status: String): TaskStatus {
            return when (status.lowercase()) {
                "pending" -> PENDING
                "in_progress", "in-progress" -> IN_PROGRESS
                "completed" -> COMPLETED
                "emergency" -> EMERGENCY
                else -> PENDING
            }
        }
    }
}
