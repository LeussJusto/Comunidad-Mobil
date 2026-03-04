package com.example.comunidadfrontmobile.core.util.mapper

import com.example.comunidadfrontmobile.data.remote.dto.UserDto
import com.example.comunidadfrontmobile.domain.model.User

fun UserDto.toDomain(): User {
    return User(
        id = this.id,
        code = this.code,
        name = this.name,
        email = this.email ?: "",
        phone = this.phone,
        role = this.role,
        isActive = this.isActive ?: true
    )
}
