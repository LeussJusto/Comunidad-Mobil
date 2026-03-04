package com.example.comunidadfrontmobile.domain.model

data class User(
    val id: String,
    val code: String,
    val name: String,
    val email: String = "",
    val phone: String? = null,
    val role: String,
    val isActive: Boolean = true
)
