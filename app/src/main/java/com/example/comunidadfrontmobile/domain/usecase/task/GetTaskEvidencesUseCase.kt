package com.example.comunidadfrontmobile.domain.usecase.task

import com.example.comunidadfrontmobile.domain.model.Evidence
import com.example.comunidadfrontmobile.domain.repository.TaskRepository

class GetTaskEvidencesUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(taskId: String): Result<List<Evidence>> {
        return taskRepository.getTaskEvidences(taskId)
    }
}
