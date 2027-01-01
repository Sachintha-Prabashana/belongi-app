package com.belongi.mobile.feature.admin.presentation.shell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.belongi.mobile.feature.admin.domain.usecase.GetAdminOverviewUseCase
import com.belongi.mobile.feature.admin.presentation.navigation.AdminDestination
import com.belongi.mobile.feature.admin.presentation.overview.toUiModel
import com.belongi.mobile.feature.auth.domain.model.AuthSessionStatus
import com.belongi.mobile.feature.auth.domain.usecase.LogoutUseCase
import com.belongi.mobile.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminShellViewModel @Inject constructor(
    observeAuthSessionUseCase: ObserveAuthSessionUseCase,
    getAdminOverviewUseCase: GetAdminOverviewUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        getAdminOverviewUseCase().let { summary ->
            AdminShellUiState(
                categoriesCount = summary.totalCategoriesCount,
                pendingClaimsCount = summary.pendingClaimsCount,
                overview = summary.toUiModel()
            )
        }
    )
    val uiState: StateFlow<AdminShellUiState> = _uiState.asStateFlow()

    private val _events = Channel<AdminShellEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            observeAuthSessionUseCase().collect { status ->
                if (status is AuthSessionStatus.Authenticated) {
                    _uiState.update {
                        it.copy(
                            adminFullName = status.user.fullName,
                            adminEmail = status.user.email,
                            adminInitials = status.user.initials
                        )
                    }
                }
            }
        }
    }

    fun onDestinationSelected(destination: AdminDestination) {
        _uiState.update { it.copy(selectedDestination = destination) }
    }

    fun onCategoriesCountUpdated(count: Int) {
        _uiState.update { it.copy(categoriesCount = count) }
    }

    fun onRefreshCategoriesRequested() {
        _uiState.update { it.copy(categoriesRefreshSignal = it.categoriesRefreshSignal + 1) }
    }

    fun onRefreshItemsRequested() {
        _uiState.update { it.copy(itemsRefreshSignal = it.itemsRefreshSignal + 1) }
    }

    fun onSignOutClicked() {
        viewModelScope.launch {
            logoutUseCase()
            _events.send(AdminShellEvent.SignedOut)
        }
    }
}
