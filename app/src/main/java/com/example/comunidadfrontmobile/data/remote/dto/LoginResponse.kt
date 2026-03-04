package com.example.comunidadfrontmobile.data.remote.dto

data class LoginResponse(
    val success: Boolean,
    val data: LoginData?,
    val message: String?
)

data class LoginData(
    val token: String,
    val user: UserDto
)

data class UserDto(
    val id: String,
    val code: String,
    val name: String,
    val email: String? = "",
    val phone: String? = null,
    val role: String,
    val isActive: Boolean? = true
)
