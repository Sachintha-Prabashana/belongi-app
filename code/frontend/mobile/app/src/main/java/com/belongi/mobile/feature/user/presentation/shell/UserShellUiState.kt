package com.belongi.mobile.feature.user.presentation.shell

import androidx.annotation.StringRes
import com.belongi.mobile.feature.user.presentation.navigation.UserDestination

enum class ReportsTabSegment {
    MY_REPORTS,
    MY_CLAIMS
}

data class UserShellUiState(
    val selectedDestination: UserDestination = UserDestination.HOME,
    val selectedReportsSegment: ReportsTabSegment = ReportsTabSegment.MY_REPORTS,
    val userFirstName: String = "",
    val userFullName: String = "",
    val userEmail: String = "",
    val userInitials: String = "U",
    val isAdmin: Boolean = false,
    val isReportSheetVisible: Boolean = false
)

sealed interface UserShellEvent {
    data object SignedOut : UserShellEvent
    data class StartReport(val type: ReportIntentType) : UserShellEvent
    data class ShowInfoMessage(@param:StringRes val messageRes: Int) : UserShellEvent
}
