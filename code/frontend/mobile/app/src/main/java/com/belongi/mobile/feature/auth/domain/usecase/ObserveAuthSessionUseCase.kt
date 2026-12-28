package com.belongi.mobile.feature.auth.domain.usecase

import com.belongi.mobile.feature.auth.domain.model.AuthSessionStatus
import com.belongi.mobile.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAuthSessionUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<AuthSessionStatus> = authRepository.observeSessionStatus()
}
