package com.belongi.mobile.feature.auth.data.remote.dto

import com.belongi.mobile.feature.auth.domain.model.AuthUser
import kotlinx.serialization.Serializable

@Serializable
data class LoginResponseDto(
    val user: LoginUserDetailsDto,
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
    val expiresIn: Long
)

@Serializable
data class LoginUserDetailsDto(
    val userId: Long,
    val fullName: String,
    val email: String,
    val profileImageUrl: String? = null,
    val role: String = "USER",
    val accountStatus: String = "ACTIVE",
    val emailVerified: Boolean = false
) {
    fun toDomain(): AuthUser = AuthUser(
        id = userId,
        fullName = fullName,
        email = email,
        profileImageUrl = profileImageUrl,
        role = role,
        accountStatus = accountStatus,
        emailVerified = emailVerified
    )
}
