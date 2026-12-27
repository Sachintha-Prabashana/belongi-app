package com.belongi.mobile.feature.auth.domain.usecase

import com.belongi.mobile.feature.auth.domain.model.EmailValidationError
import com.belongi.mobile.feature.auth.domain.model.PasswordValidationError
import javax.inject.Inject

data class LoginValidationResult(
    val emailError: EmailValidationError? = null,
    val passwordError: PasswordValidationError? = null
) {
    val isValid: Boolean get() = emailError == null && passwordError == null
}

/**
 * Pure Kotlin domain validation matching backend LoginReqDTO (@Email, @NotBlank, password 8..72).
 * Returns typed enum codes so all user-facing strings live in res/values/strings.xml.
 */
class ValidateLoginInputUseCase @Inject constructor() {

    operator fun invoke(email: String, password: String): LoginValidationResult {
        val trimmedEmail = email.trim()
        val emailError = when {
            trimmedEmail.isEmpty() -> EmailValidationError.REQUIRED
            !EMAIL_REGEX.matches(trimmedEmail) -> EmailValidationError.INVALID_FORMAT
            else -> null
        }

        val passwordError = when {
            password.isBlank() -> PasswordValidationError.REQUIRED
            password.length < MIN_PASSWORD_LENGTH -> PasswordValidationError.TOO_SHORT
            password.length > MAX_PASSWORD_LENGTH -> PasswordValidationError.TOO_LONG
            else -> null
        }

        return LoginValidationResult(
            emailError = emailError,
            passwordError = passwordError
        )
    }

    private companion object {
        const val MIN_PASSWORD_LENGTH = 8
        const val MAX_PASSWORD_LENGTH = 72
        val EMAIL_REGEX = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]{2,}$""")
    }
}
