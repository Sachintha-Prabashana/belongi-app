package com.belongi.mobile.feature.auth.domain.usecase

import com.belongi.mobile.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class GetRememberedEmailUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): String = authRepository.getRememberedEmail()
}
