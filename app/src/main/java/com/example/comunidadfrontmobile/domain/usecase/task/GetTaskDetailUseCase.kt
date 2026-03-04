package com.example.comunidadfrontmobile.domain.usecase.task

import com.example.comunidadfrontmobile.domain.model.TaskDetail
import com.example.comunidadfrontmobile.domain.repository.TaskRepository

class GetTaskDetailUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(taskId: String): Result<TaskDetail> {
        return taskRepository.getTaskById(taskId)
    }
}
