package com.belongi.mobile.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.belongi.mobile.feature.auth.domain.model.AuthSessionStatus
import com.belongi.mobile.feature.auth.domain.usecase.LogoutUseCase
import com.belongi.mobile.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppSessionViewModel @Inject constructor(
    observeAuthSessionUseCase: ObserveAuthSessionUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    val sessionStatus: StateFlow<AuthSessionStatus> = observeAuthSessionUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AuthSessionStatus.Loading
        )

    fun signOut() {
        viewModelScope.launch {
            logoutUseCase()
        }
    }
}
