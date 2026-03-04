package com.example.comunidadfrontmobile.data.local.dao

import androidx.room.*
import com.example.comunidadfrontmobile.data.local.entity.PendingEvidenceEntity

@Dao
interface PendingEvidenceDao {
    
    @Query("SELECT * FROM pending_evidences WHERE taskId = :taskId AND type IN ('PHOTO', 'AUDIO', 'VOUCHER')")
    suspend fun getEvidencesByTaskId(taskId: String): List<PendingEvidenceEntity>
    
    @Query("SELECT * FROM pending_evidences WHERE taskId = :taskId AND type = 'VIDEO'")
    suspend fun getIncidentsByTaskId(taskId: String): List<PendingEvidenceEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(evidence: PendingEvidenceEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(evidences: List<PendingEvidenceEntity>)
    
    @Delete
    suspend fun delete(evidence: PendingEvidenceEntity)
    
    @Query("DELETE FROM pending_evidences WHERE id = :evidenceId")
    suspend fun deleteById(evidenceId: String)
    
    @Query("DELETE FROM pending_evidences WHERE taskId = :taskId")
    suspend fun deleteByTaskId(taskId: String)
    
    @Query("SELECT COUNT(*) FROM pending_evidences WHERE taskId = :taskId")
    suspend fun getCountByTaskId(taskId: String): Int
}
