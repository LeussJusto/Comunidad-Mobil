package com.example.comunidadfrontmobile.domain.usecase.notification

import com.example.comunidadfrontmobile.domain.model.Notification
import com.example.comunidadfrontmobile.domain.repository.NotificationRepository

class GetMyNotificationsUseCase(
    private val notificationRepository: NotificationRepository
) {
    suspend operator fun invoke(): Result<List<Notification>> {
        return notificationRepository.getMyNotifications()
    }
}
