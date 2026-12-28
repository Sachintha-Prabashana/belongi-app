package com.belongi.mobile.feature.auth.domain.usecase

import com.belongi.mobile.feature.auth.domain.model.RegisterFailure
import com.belongi.mobile.feature.auth.domain.model.RegisterResult
import com.belongi.mobile.feature.auth.domain.repository.AuthRepository
import com.belongi.mobile.feature.auth.domain.repository.RegisterDomainException
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val validateRegistrationInput: ValidateRegistrationInputUseCase
) {
    suspend operator fun invoke(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
        phoneNumber: String = "",
        acceptedTerms: Boolean
    ): RegisterResult {
        val validation = validateRegistrationInput(
            fullName = fullName,
            email = email,
            password = password,
            confirmPassword = confirmPassword,
            phoneNumber = phoneNumber,
            acceptedTerms = acceptedTerms
        )
        if (!validation.isValid) {
            return RegisterResult.ValidationError(
                fullNameError = validation.fullNameError,
                emailError = validation.emailError,
                passwordError = validation.passwordError,
                confirmPasswordError = validation.confirmPasswordError,
                phoneNumberError = validation.phoneNumberError,
                termsNotAccepted = validation.termsNotAccepted
            )
        }

        val normalizedEmail = email.trim()
        val normalizedPhone = phoneNumber.trim().ifBlank { null }
        return authRepository.register(
            fullName = fullName.trim(),
            email = normalizedEmail,
            password = password,
            confirmPassword = confirmPassword,
            phoneNumber = normalizedPhone
        ).fold(
            onSuccess = { RegisterResult.Success(email = normalizedEmail) },
            onFailure = { error ->
                val reason = (error as? RegisterDomainException)?.failure ?: RegisterFailure.SERVER
                RegisterResult.Failure(reason)
            }
        )
    }
}
