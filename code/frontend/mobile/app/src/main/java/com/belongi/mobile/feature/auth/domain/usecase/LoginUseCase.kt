package com.belongi.mobile.feature.auth.domain.usecase

import com.belongi.mobile.feature.auth.domain.model.LoginFailure
import com.belongi.mobile.feature.auth.domain.model.LoginResult
import com.belongi.mobile.feature.auth.domain.repository.AuthRepository
import com.belongi.mobile.feature.auth.domain.repository.LoginDomainException
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val validateLoginInput: ValidateLoginInputUseCase
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        rememberMe: Boolean
    ): LoginResult {
        val validation = validateLoginInput(email, password)
        if (!validation.isValid) {
            return LoginResult.ValidationError(
                emailError = validation.emailError,
                passwordError = validation.passwordError
            )
        }

        return authRepository.login(
            email = email.trim(),
            password = password,
            rememberMe = rememberMe
        ).fold(
            onSuccess = { user -> LoginResult.Success(user) },
            onFailure = { error ->
                val reason = (error as? LoginDomainException)?.failure ?: LoginFailure.SERVER
                LoginResult.Failure(reason)
            }
        )
    }
}
