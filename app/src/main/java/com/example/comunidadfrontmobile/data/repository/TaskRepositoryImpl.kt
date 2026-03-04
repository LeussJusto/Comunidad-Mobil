package com.example.comunidadfrontmobile.data.repository

import android.content.Context
import com.example.comunidadfrontmobile.core.network.RetrofitClient
import com.example.comunidadfrontmobile.core.util.mapper.toDomain
import com.example.comunidadfrontmobile.data.remote.api.TaskApiService
import com.example.comunidadfrontmobile.domain.model.Evidence
import com.example.comunidadfrontmobile.domain.model.Task
import com.example.comunidadfrontmobile.domain.model.TaskDetail
import com.example.comunidadfrontmobile.domain.model.Voucher
import com.example.comunidadfrontmobile.domain.repository.TaskRepository

class TaskRepositoryImpl(context: Context) : TaskRepository {
    
    private val taskApi: TaskApiService = RetrofitClient.createAuthenticatedService(context)
    
    override suspend fun getMyTasks(): Result<List<Task>> {
        return try {
            val response = taskApi.getMyTasks()
            
            if (response.isSuccessful && response.body()?.success == true) {
                val tasks = response.body()?.data?.map { it.toDomain() } ?: emptyList()
                Result.success(tasks)
            } else {
                val errorMessage = response.body()?.message ?: "Error al obtener tareas"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getTaskById(taskId: String): Result<TaskDetail> {
        return try {
            val response = taskApi.getTaskById(taskId)
            
            if (response.isSuccessful && response.body()?.success == true) {
                val taskDetail = response.body()?.data?.toDomain()
                if (taskDetail != null) {
                    Result.success(taskDetail)
                } else {
                    Result.failure(Exception("No se recibieron datos de la tarea"))
                }
            } else {
                val errorMessage = response.body()?.message ?: "Error al obtener detalles de la tarea"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getTaskEvidences(taskId: String): Result<List<Evidence>> {
        return try {
            val response = taskApi.getTaskEvidences(taskId)
            
            if (response.isSuccessful && response.body()?.success == true) {
                val evidences = response.body()?.data?.map { it.toDomain() } ?: emptyList()
                Result.success(evidences)
            } else {
                val errorMessage = response.body()?.message ?: "Error al obtener evidencias"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getTaskVouchers(taskId: String): Result<List<Voucher>> {
        return try {
            val response = taskApi.getTaskVouchers(taskId)
            
            if (response.isSuccessful && response.body()?.success == true) {
                val vouchers = response.body()?.data?.vouchers?.map { it.toDomain() } ?: emptyList()
                Result.success(vouchers)
            } else {
                val errorMessage = response.body()?.message ?: "Error al obtener comprobantes"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
