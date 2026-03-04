package com.example.comunidadfrontmobile.data.repository

import com.example.comunidadfrontmobile.core.network.RetrofitClient
import com.example.comunidadfrontmobile.core.util.TokenManager
import com.example.comunidadfrontmobile.core.util.mapper.toDomain
import com.example.comunidadfrontmobile.data.remote.api.AuthApiService
import com.example.comunidadfrontmobile.data.remote.dto.LoginRequest
import com.example.comunidadfrontmobile.domain.model.AuthToken
import com.example.comunidadfrontmobile.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val tokenManager: TokenManager
) : AuthRepository {
    
    private val authApi: AuthApiService = RetrofitClient.createService()

    override suspend fun login(code: String, password: String): Result<AuthToken> {
        return try {
            val response = authApi.login(LoginRequest(code, password))
            
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data
                if (data != null) {
                    // Convertir DTO a modelo de dominio
                    val authToken = data.toDomain()
                    
                    // Guardar token y datos del usuario
                    tokenManager.saveToken(authToken.token)
                    tokenManager.saveUserData(
                        id = authToken.user.id,
                        name = authToken.user.name,
                        code = authToken.user.code,
                        email = authToken.user.email,
                        role = authToken.user.role
                    )
                    Result.success(authToken)
                } else {
                    Result.failure(Exception("No se recibieron datos del servidor"))
                }
            } else {
                val errorMessage = response.body()?.message ?: "Error al iniciar sesión"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        tokenManager.clearToken()
    }

    override fun isLoggedIn(): Boolean {
        return tokenManager.isLoggedIn()
    }
}
