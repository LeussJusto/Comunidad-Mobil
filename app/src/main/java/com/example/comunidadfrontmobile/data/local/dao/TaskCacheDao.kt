package com.example.comunidadfrontmobile.data.local.dao

import androidx.room.*
import com.example.comunidadfrontmobile.data.local.entity.TaskCacheEntity

@Dao
interface TaskCacheDao {
    
    @Query("SELECT * FROM task_cache WHERE id = :taskId")
    suspend fun getTaskById(taskId: String): TaskCacheEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskCacheEntity)
    
    @Delete
    suspend fun delete(task: TaskCacheEntity)
    
    @Query("DELETE FROM task_cache WHERE id = :taskId")
    suspend fun deleteById(taskId: String)
    
    @Query("DELETE FROM task_cache WHERE cachedAt < :expirationTime")
    suspend fun deleteExpiredTasks(expirationTime: Long)
    
    @Query("SELECT * FROM task_cache")
    suspend fun getAllCachedTasks(): List<TaskCacheEntity>
}
