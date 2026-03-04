package com.example.comunidadfrontmobile.data.remote.api

import com.example.comunidadfrontmobile.data.remote.dto.EventsResponse
import retrofit2.Response
import retrofit2.http.GET

interface EventApiService {
    
    @GET("events")
    suspend fun getAllEvents(): Response<EventsResponse>
}
