package com.belongi.mobile.feature.admin.presentation.shell

import com.belongi.mobile.feature.admin.presentation.navigation.AdminDestination
import com.belongi.mobile.feature.admin.presentation.overview.AdminOverviewUiModel

data class AdminShellUiState(
    val selectedDestination: AdminDestination = AdminDestination.OVERVIEW,
    val adminFullName: String = "",
    val adminEmail: String = "",
    val adminInitials: String = "BA",
    val categoriesCount: Int = 0,
    val categoriesRefreshSignal: Int = 0,
    val itemsRefreshSignal: Int = 0,
    val pendingClaimsCount: Int = 0,
    val overview: AdminOverviewUiModel = AdminOverviewUiModel()
)

sealed interface AdminShellEvent {
    data object SignedOut : AdminShellEvent
}
