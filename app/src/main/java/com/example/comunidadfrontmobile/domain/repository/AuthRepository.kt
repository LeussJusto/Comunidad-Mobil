package com.example.comunidadfrontmobile.domain.repository

import com.example.comunidadfrontmobile.domain.model.AuthToken

interface AuthRepository {
    suspend fun login(code: String, password: String): Result<AuthToken>
    suspend fun logout()
    fun isLoggedIn(): Boolean
}
