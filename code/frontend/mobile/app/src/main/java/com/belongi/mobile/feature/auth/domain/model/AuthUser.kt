package com.belongi.mobile.feature.auth.domain.model

data class AuthUser(
    val id: Long,
    val fullName: String,
    val email: String,
    val profileImageUrl: String? = null,
    val role: String = "USER",
    val accountStatus: String = "ACTIVE",
    val emailVerified: Boolean = false
)
