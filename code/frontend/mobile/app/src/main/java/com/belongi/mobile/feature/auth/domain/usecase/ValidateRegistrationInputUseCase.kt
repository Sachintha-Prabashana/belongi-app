package com.belongi.mobile.feature.auth.domain.usecase

import com.belongi.mobile.feature.auth.domain.model.ConfirmPasswordValidationError
import com.belongi.mobile.feature.auth.domain.model.FullNameValidationError
import com.belongi.mobile.feature.auth.domain.model.PhoneNumberValidationError
import com.belongi.mobile.feature.auth.domain.model.RegisterEmailValidationError
import com.belongi.mobile.feature.auth.domain.model.RegisterPasswordValidationError
import javax.inject.Inject

data class RegistrationValidationResult(
    val fullNameError: FullNameValidationError? = null,
    val emailError: RegisterEmailValidationError? = null,
    val passwordError: RegisterPasswordValidationError? = null,
    val confirmPasswordError: ConfirmPasswordValidationError? = null,
    val phoneNumberError: PhoneNumberValidationError? = null,
    val termsNotAccepted: Boolean = false
) {
    val isValid: Boolean
        get() = fullNameError == null &&
            emailError == null &&
            passwordError == null &&
            confirmPasswordError == null &&
            phoneNumberError == null &&
            !termsNotAccepted
}

class ValidateRegistrationInputUseCase @Inject constructor() {

    operator fun invoke(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
        phoneNumber: String = "",
        acceptedTerms: Boolean
    ): RegistrationValidationResult {
        val trimmedName = fullName.trim()
        val fullNameError = when {
            trimmedName.isEmpty() -> FullNameValidationError.REQUIRED
            trimmedName.length > AuthValidationRules.MAX_FULL_NAME_LENGTH -> FullNameValidationError.TOO_LONG
            else -> null
        }

        val trimmedEmail = email.trim()
        val emailError = when {
            trimmedEmail.isEmpty() -> RegisterEmailValidationError.REQUIRED
            trimmedEmail.length > AuthValidationRules.MAX_EMAIL_LENGTH -> RegisterEmailValidationError.TOO_LONG
            !AuthValidationRules.ASCII_EMAIL_REGEX.matches(trimmedEmail) -> RegisterEmailValidationError.INVALID_FORMAT
            else -> null
        }

        val passwordError = when {
            password.isBlank() -> RegisterPasswordValidationError.REQUIRED
            password.length < AuthValidationRules.MIN_PASSWORD_LENGTH -> RegisterPasswordValidationError.TOO_SHORT
            password.length > AuthValidationRules.MAX_PASSWORD_LENGTH -> RegisterPasswordValidationError.TOO_LONG
            !password.any { it.isDigit() } -> RegisterPasswordValidationError.MISSING_NUMBER
            else -> null
        }

        val confirmPasswordError = when {
            confirmPassword.isBlank() -> ConfirmPasswordValidationError.REQUIRED
            confirmPassword != password -> ConfirmPasswordValidationError.MISMATCH
            else -> null
        }

        val trimmedPhone = phoneNumber.trim()
        val phoneNumberError = if (trimmedPhone.length > AuthValidationRules.MAX_PHONE_NUMBER_LENGTH) {
            PhoneNumberValidationError.TOO_LONG
        } else {
            null
        }

        return RegistrationValidationResult(
            fullNameError = fullNameError,
            emailError = emailError,
            passwordError = passwordError,
            confirmPasswordError = confirmPasswordError,
            phoneNumberError = phoneNumberError,
            termsNotAccepted = !acceptedTerms
        )
    }
}
