package com.belongi.mobile.feature.auth.domain.model

sealed interface AuthSessionStatus {
    data object Loading : AuthSessionStatus
    data object Unauthenticated : AuthSessionStatus
    data class Authenticated(val user: AuthUser) : AuthSessionStatus
}
