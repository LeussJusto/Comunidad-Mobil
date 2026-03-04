package com.example.comunidadfrontmobile.domain.usecase.event

import com.example.comunidadfrontmobile.domain.model.Event
import com.example.comunidadfrontmobile.domain.repository.EventRepository

class GetAllEventsUseCase(
    private val eventRepository: EventRepository
) {
    suspend operator fun invoke(): Result<List<Event>> {
        return eventRepository.getAllEvents()
    }
}
