package com.example.comunidadfrontmobile.domain.model

data class Event(
    val id: String,
    val title: String,
    val description: String,
    val type: EventType,
    val priority: EventPriority,
    val scheduledDate: String,
    val location: String?,
    val assignedTo: List<AssignedUser>,
    val createdBy: CreatedBy?,
    val createdAt: String,
    val updatedAt: String
)

enum class EventType(val displayName: String) {
    MEETING("Reunión"),
    INSPECTION("Inspección"),
    TRAINING("Capacitación"),
    WORK("Trabajo"),
    OTHER("Otro");
    
    companion object {
        fun fromString(type: String): EventType {
            return when (type.lowercase()) {
                "meeting" -> MEETING
                "inspection" -> INSPECTION
                "training" -> TRAINING
                "work" -> WORK
                else -> OTHER
            }
        }
    }
}

enum class EventPriority {
    LOW,
    NORMAL,
    HIGH,
    URGENT;
    
    companion object {
        fun fromString(priority: String): EventPriority {
            return when (priority.lowercase()) {
                "low" -> LOW
                "normal" -> NORMAL
                "high" -> HIGH
                "urgent" -> URGENT
                else -> NORMAL
            }
        }
    }
}
