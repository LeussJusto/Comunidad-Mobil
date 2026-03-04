package com.example.comunidadfrontmobile.domain.usecase.task

import com.example.comunidadfrontmobile.domain.model.Task
import com.example.comunidadfrontmobile.domain.repository.TaskRepository

class GetMyTasksUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(): Result<List<Task>> {
        return taskRepository.getMyTasks()
    }
}
