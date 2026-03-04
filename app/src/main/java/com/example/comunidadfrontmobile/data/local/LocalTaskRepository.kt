package com.example.comunidadfrontmobile.data.local

import android.net.Uri
import com.example.comunidadfrontmobile.data.local.dao.PendingEvidenceDao
import com.example.comunidadfrontmobile.data.local.dao.TaskCacheDao
import com.example.comunidadfrontmobile.data.local.entity.PendingEvidenceEntity
import com.example.comunidadfrontmobile.data.local.entity.TaskCacheEntity
import com.example.comunidadfrontmobile.domain.model.AssignedUser
import com.example.comunidadfrontmobile.domain.model.CreatedBy
import com.example.comunidadfrontmobile.domain.model.TaskDetail
import com.example.comunidadfrontmobile.domain.model.TaskStatus
import java.io.File

class LocalTaskRepository(
    private val pendingEvidenceDao: PendingEvidenceDao,
    private val taskCacheDao: TaskCacheDao
) {
    
    companion object {
        private const val CACHE_VALIDITY_MS = 5 * 60 * 1000L // 5 minutos
    }
    
    // ==================== EVIDENCIAS PENDIENTES ====================
    
    suspend fun savePendingEvidence(
        taskId: String,
        id: String,
        type: String,
        category: String,
        file: File,
        uri: Uri
    ) {
        val entity = PendingEvidenceEntity(
            id = id,
            taskId = taskId,
            type = type,
            category = category,
            filePath = file.absolutePath,
            uriString = uri.toString(),
            timestamp = System.currentTimeMillis()
        )
        pendingEvidenceDao.insert(entity)
    }
    
    suspend fun getPendingEvidences(taskId: String): List<PendingEvidenceEntity> {
        return pendingEvidenceDao.getEvidencesByTaskId(taskId)
            .filter { File(it.filePath).exists() } // Solo devolver si el archivo existe
    }
    
    suspend fun getPendingIncidents(taskId: String): List<PendingEvidenceEntity> {
        return pendingEvidenceDao.getIncidentsByTaskId(taskId)
            .filter { File(it.filePath).exists() } // Solo devolver si el archivo existe
    }
    
    suspend fun deletePendingEvidence(evidenceId: String) {
        pendingEvidenceDao.deleteById(evidenceId)
    }
    
    suspend fun clearPendingEvidences(taskId: String) {
        pendingEvidenceDao.deleteByTaskId(taskId)
    }
    
    suspend fun getPendingEvidencesCount(taskId: String): Int {
        return pendingEvidenceDao.getCountByTaskId(taskId)
    }
    
    // ==================== CACHÉ DE TAREAS ====================
    
    suspend fun saveTaskToCache(taskDetail: TaskDetail) {
        val entity = TaskCacheEntity(
            id = taskDetail.id,
            title = taskDetail.title,
            description = taskDetail.description,
            status = taskDetail.status.name,
            statusDisplayName = taskDetail.status.displayName,
            isEmergency = taskDetail.isEmergency,
            scheduledDate = taskDetail.scheduledDate,
            location = taskDetail.location,
            notes = taskDetail.notes,
            assignedToId = taskDetail.assignedTo?.id,
            assignedToName = taskDetail.assignedTo?.name,
            assignedToCode = taskDetail.assignedTo?.code,
            createdById = taskDetail.createdBy?.id,
            createdByName = taskDetail.createdBy?.name,
            createdByCode = taskDetail.createdBy?.code,
            createdAt = taskDetail.createdAt,
            updatedAt = taskDetail.updatedAt,
            progress = taskDetail.progress,
            cachedAt = System.currentTimeMillis()
        )
        taskCacheDao.insert(entity)
    }
    
    suspend fun getTaskFromCache(taskId: String): TaskDetail? {
        val entity = taskCacheDao.getTaskById(taskId) ?: return null
        
        return TaskDetail(
            id = entity.id,
            title = entity.title,
            description = entity.description,
            status = TaskStatus.valueOf(entity.status),
            isEmergency = entity.isEmergency,
            scheduledDate = entity.scheduledDate,
            location = entity.location,
            notes = entity.notes,
            assignedTo = if (entity.assignedToId != null) {
                AssignedUser(
                    id = entity.assignedToId,
                    name = entity.assignedToName ?: "",
                    code = entity.assignedToCode ?: ""
                )
            } else null,
            createdBy = if (entity.createdById != null) {
                CreatedBy(
                    id = entity.createdById,
                    name = entity.createdByName ?: "",
                    code = entity.createdByCode ?: ""
                )
            } else null,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
            progress = entity.progress
        )
    }
    
    suspend fun isTaskCacheValid(taskId: String): Boolean {
        val entity = taskCacheDao.getTaskById(taskId) ?: return false
        val age = System.currentTimeMillis() - entity.cachedAt
        return age < CACHE_VALIDITY_MS
    }
    
    suspend fun invalidateTaskCache(taskId: String) {
        taskCacheDao.deleteById(taskId)
    }
    
    suspend fun clearExpiredCache() {
        val expirationTime = System.currentTimeMillis() - CACHE_VALIDITY_MS
        taskCacheDao.deleteExpiredTasks(expirationTime)
    }
    
    suspend fun getAllCachedTasks(): List<TaskCacheEntity> {
        return taskCacheDao.getAllCachedTasks()
    }
}
