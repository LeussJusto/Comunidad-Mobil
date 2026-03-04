package com.example.comunidadfrontmobile.domain.usecase.notification

import com.example.comunidadfrontmobile.domain.repository.NotificationRepository

class MarkAsReadUseCase(
    private val notificationRepository: NotificationRepository
) {
    suspend operator fun invoke(notificationId: String): Result<Boolean> {
        return notificationRepository.markAsRead(notificationId)
    }
}
