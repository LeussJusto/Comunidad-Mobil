package com.example.comunidadfrontmobile.core.util.mapper

import com.example.comunidadfrontmobile.data.remote.dto.LoginData
import com.example.comunidadfrontmobile.domain.model.AuthToken

fun LoginData.toDomain(): AuthToken {
    return AuthToken(
        token = this.token,
        user = this.user.toDomain()
    )
}
