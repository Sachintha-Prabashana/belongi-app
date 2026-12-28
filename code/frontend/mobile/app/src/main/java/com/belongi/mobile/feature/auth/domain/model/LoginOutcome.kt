package com.belongi.mobile.feature.auth.domain.model

enum class EmailValidationError {
    REQUIRED,
    INVALID_FORMAT
}

enum class PasswordValidationError {
    REQUIRED,
    TOO_SHORT,
    TOO_LONG
}

enum class LoginFailure {
    INVALID_CREDENTIALS,
    ACCOUNT_INACTIVE,
    NETWORK,
    SERVER,
    CONFIGURATION
}

sealed interface LoginResult {
    data class Success(val user: AuthUser) : LoginResult
    data class ValidationError(
        val emailError: EmailValidationError? = null,
        val passwordError: PasswordValidationError? = null
    ) : LoginResult
    data class Failure(val reason: LoginFailure) : LoginResult
}
