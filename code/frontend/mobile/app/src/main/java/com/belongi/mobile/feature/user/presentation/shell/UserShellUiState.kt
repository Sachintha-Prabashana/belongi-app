package com.belongi.mobile.feature.user.presentation.shell

import androidx.annotation.StringRes
import com.belongi.mobile.feature.user.presentation.navigation.UserDestination

data class UserShellUiState(
    val selectedDestination: UserDestination = UserDestination.HOME,
    val userFirstName: String = "",
    val userFullName: String = "",
    val userEmail: String = "",
    val userInitials: String = "U",
    val isAdmin: Boolean = false,
    val isReportSheetVisible: Boolean = false,
    @param:StringRes val infoBannerRes: Int? = null
)

sealed interface UserShellEvent {
    data object SignedOut : UserShellEvent
    data class StartReport(val type: ReportIntentType) : UserShellEvent
}
