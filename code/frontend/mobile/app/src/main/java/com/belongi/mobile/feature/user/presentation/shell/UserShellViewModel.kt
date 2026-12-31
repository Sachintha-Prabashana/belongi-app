package com.belongi.mobile.feature.user.presentation.shell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.belongi.mobile.R
import com.belongi.mobile.feature.auth.domain.model.AuthSessionStatus
import com.belongi.mobile.feature.auth.domain.usecase.LogoutUseCase
import com.belongi.mobile.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import com.belongi.mobile.feature.user.presentation.navigation.UserDestination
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
class UserShellViewModel @Inject constructor(
    observeAuthSessionUseCase: ObserveAuthSessionUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserShellUiState())
    val uiState: StateFlow<UserShellUiState> = _uiState.asStateFlow()

    private val _events = Channel<UserShellEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            observeAuthSessionUseCase().collect { status ->
                if (status is AuthSessionStatus.Authenticated) {
                    val user = status.user
                    _uiState.update {
                        it.copy(
                            userFirstName = user.firstName,
                            userFullName = user.fullName,
                            userEmail = user.email,
                            userInitials = user.initials,
                            isAdmin = user.isAdmin
                        )
                    }
                }
            }
        }
    }

    fun onDestinationSelected(destination: UserDestination) {
        _uiState.update {
            it.copy(selectedDestination = destination)
        }
    }

    fun onReportsSegmentSelected(segment: ReportsTabSegment) {
        _uiState.update {
            it.copy(selectedReportsSegment = segment)
        }
    }

    fun openReportsWithSegment(segment: ReportsTabSegment) {
        _uiState.update {
            it.copy(
                selectedDestination = UserDestination.REPORTS,
                selectedReportsSegment = segment
            )
        }
    }

    fun onOpenReportSheet() {
        if (_uiState.value.isAdmin) {
            _uiState.update { it.copy(isReportSheetVisible = false) }
            viewModelScope.launch {
                _events.send(UserShellEvent.ShowInfoMessage(R.string.item_error_admin_cannot_report))
            }
            return
        }
        _uiState.update { it.copy(isReportSheetVisible = true) }
    }

    fun onDismissReportSheet() {
        _uiState.update { it.copy(isReportSheetVisible = false) }
    }

    fun onReportTypeSelected(type: ReportIntentType) {
        _uiState.update { it.copy(isReportSheetVisible = false) }
        viewModelScope.launch {
            _events.send(UserShellEvent.StartReport(type))
        }
    }

    fun onSignOutClicked() {
        viewModelScope.launch {
            logoutUseCase()
            _events.send(UserShellEvent.SignedOut)
        }
    }
}
