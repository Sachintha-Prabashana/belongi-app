package com.belongi.mobile.feature.auth.domain.repository

import com.belongi.mobile.feature.auth.domain.model.AuthUser
import com.belongi.mobile.feature.auth.domain.model.LoginFailure

interface AuthRepository {
    suspend fun getRememberedEmail(): String
    suspend fun clearRememberedEmail()
    suspend fun login(
        email: String,
        password: String,
        rememberMe: Boolean
    ): Result<AuthUser>
    suspend fun logout()
}

class LoginDomainException(val failure: LoginFailure) : Exception(failure.name)
