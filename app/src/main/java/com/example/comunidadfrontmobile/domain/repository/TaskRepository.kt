package com.example.comunidadfrontmobile.domain.repository

import com.example.comunidadfrontmobile.domain.model.Evidence
import com.example.comunidadfrontmobile.domain.model.Task
import com.example.comunidadfrontmobile.domain.model.TaskDetail
import com.example.comunidadfrontmobile.domain.model.Voucher

interface TaskRepository {
    suspend fun getMyTasks(): Result<List<Task>>
    suspend fun getTaskById(taskId: String): Result<TaskDetail>
    suspend fun getTaskEvidences(taskId: String): Result<List<Evidence>>
    suspend fun getTaskVouchers(taskId: String): Result<List<Voucher>>
}
