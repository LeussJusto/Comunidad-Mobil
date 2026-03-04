package com.example.comunidadfrontmobile.domain.repository

import com.example.comunidadfrontmobile.domain.model.Event

interface EventRepository {
    suspend fun getAllEvents(): Result<List<Event>>
}
