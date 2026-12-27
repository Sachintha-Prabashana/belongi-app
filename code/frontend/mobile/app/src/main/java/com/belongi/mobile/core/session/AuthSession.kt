package com.belongi.mobile.core.session

import com.belongi.mobile.feature.auth.domain.model.AuthUser
import kotlinx.serialization.Serializable

@Serializable
data class StoredSessionPayload(
    val accessToken: String = "",
    val refreshToken: String = "",
    val tokenType: String = "Bearer",
    val expiresAtEpochSeconds: Long = 0L,
    val userId: Long = 0L,
    val fullName: String = "",
    val email: String = "",
    val profileImageUrl: String? = null,
    val role: String = "USER",
    val accountStatus: String = "ACTIVE",
    val emailVerified: Boolean = false
) {
    val isPresent: Boolean
        get() = accessToken.isNotBlank() && refreshToken.isNotBlank() && userId > 0L

    fun isAccessTokenValid(nowEpochSeconds: Long): Boolean =
        isPresent && expiresAtEpochSeconds > nowEpochSeconds + EXPIRY_LEEWAY_SECONDS

    fun toAuthUser(): AuthUser = AuthUser(
        id = userId,
        fullName = fullName,
        email = email,
        profileImageUrl = profileImageUrl,
        role = role,
        accountStatus = accountStatus,
        emailVerified = emailVerified
    )

    companion object {
        private const val EXPIRY_LEEWAY_SECONDS = 15L
    }
}

sealed interface SessionState {
    data object Loading : SessionState
    data object Unauthenticated : SessionState
    data class Authenticated(val user: AuthUser) : SessionState
}
