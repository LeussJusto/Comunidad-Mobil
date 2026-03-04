package com.example.comunidadfrontmobile.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_evidences")
data class PendingEvidenceEntity(
    @PrimaryKey
    val id: String,
    val taskId: String,
    val type: String, // PHOTO, AUDIO, VIDEO
    val category: String, // EVIDENCE, INCIDENT, VOUCHER
    val filePath: String,
    val uriString: String,
    val timestamp: Long
)
