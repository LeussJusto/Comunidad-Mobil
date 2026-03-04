package com.example.comunidadfrontmobile.domain.usecase.notification

import com.example.comunidadfrontmobile.domain.repository.NotificationRepository

class GetUnreadCountUseCase(
    private val notificationRepository: NotificationRepository
) {
    suspend operator fun invoke(): Result<Int> {
        return notificationRepository.getUnreadCount()
    }
}
