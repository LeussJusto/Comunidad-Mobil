package com.example.comunidadfrontmobile.domain.usecase.auth

import com.example.comunidadfrontmobile.domain.model.AuthToken
import com.example.comunidadfrontmobile.domain.repository.AuthRepository

class LoginUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(code: String, password: String): Result<AuthToken> {
        if (code.isBlank()) {
            return Result.failure(Exception("El código de usuario es requerido"))
        }
        if (password.isBlank()) {
            return Result.failure(Exception("La contraseña es requerida"))
        }
        return authRepository.login(code, password)
    }
}
