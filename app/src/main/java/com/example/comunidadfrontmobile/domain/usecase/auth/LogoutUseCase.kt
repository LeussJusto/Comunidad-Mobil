package com.example.comunidadfrontmobile.domain.usecase.auth

import com.example.comunidadfrontmobile.domain.repository.AuthRepository

class LogoutUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke() {
        authRepository.logout()
    }
}
