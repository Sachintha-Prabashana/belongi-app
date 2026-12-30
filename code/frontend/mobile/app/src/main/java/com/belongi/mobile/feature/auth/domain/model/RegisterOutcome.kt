package com.belongi.mobile.feature.auth.domain.model

enum class FullNameValidationError {
    REQUIRED,
    TOO_LONG
}

enum class RegisterEmailValidationError {
    REQUIRED,
    INVALID_FORMAT,
    TOO_LONG
}

enum class RegisterPasswordValidationError {
    REQUIRED,
    TOO_SHORT,
    TOO_LONG,
    MISSING_NUMBER
}

enum class ConfirmPasswordValidationError {
    REQUIRED,
    MISMATCH
}

enum class PhoneNumberValidationError {
    TOO_LONG
}

enum class RegisterFailure {
    EMAIL_ALREADY_EXISTS,
    INVALID_INPUT,
    NETWORK,
    SERVER,
    CONFIGURATION
}

sealed interface RegisterResult {
    data class Success(val email: String) : RegisterResult
    data class ValidationError(
        val fullNameError: FullNameValidationError? = null,
        val emailError: RegisterEmailValidationError? = null,
        val passwordError: RegisterPasswordValidationError? = null,
        val confirmPasswordError: ConfirmPasswordValidationError? = null,
        val phoneNumberError: PhoneNumberValidationError? = null,
        val termsNotAccepted: Boolean = false
    ) : RegisterResult
    data class Failure(val reason: RegisterFailure) : RegisterResult
}
