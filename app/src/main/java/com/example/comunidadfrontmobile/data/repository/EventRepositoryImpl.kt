package com.example.comunidadfrontmobile.data.repository

import android.content.Context
import com.example.comunidadfrontmobile.core.network.RetrofitClient
import com.example.comunidadfrontmobile.core.util.mapper.toDomain
import com.example.comunidadfrontmobile.data.remote.api.EventApiService
import com.example.comunidadfrontmobile.domain.model.Event
import com.example.comunidadfrontmobile.domain.repository.EventRepository

class EventRepositoryImpl(context: Context) : EventRepository {
    
    private val eventApi: EventApiService = RetrofitClient.createAuthenticatedService(context)
    
    override suspend fun getAllEvents(): Result<List<Event>> {
        return try {
            val response = eventApi.getAllEvents()
            
            if (response.isSuccessful && response.body()?.success == true) {
                val events = response.body()?.data?.map { it.toDomain() } ?: emptyList()
                Result.success(events)
            } else {
                val errorMessage = response.body()?.message ?: "Error al obtener eventos"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
