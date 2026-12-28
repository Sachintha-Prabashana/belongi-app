package com.belongi.mobile.feature.auth.domain.repository

import com.belongi.mobile.feature.auth.domain.model.AuthUser
import com.belongi.mobile.feature.auth.domain.model.LoginFailure
import com.belongi.mobile.feature.auth.domain.model.RegisterFailure

interface AuthRepository {
    suspend fun getRememberedEmail(): String
    suspend fun clearRememberedEmail()
    suspend fun login(
        email: String,
        password: String,
        rememberMe: Boolean
    ): Result<AuthUser>
    suspend fun register(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
        phoneNumber: String? = null
    ): Result<Unit>
    suspend fun logout()
}

class LoginDomainException(val failure: LoginFailure) : Exception(failure.name)

class RegisterDomainException(val failure: RegisterFailure) : Exception(failure.name)
