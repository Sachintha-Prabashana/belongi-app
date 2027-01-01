package com.belongi.mobile.feature.home.presentation

import androidx.annotation.StringRes
import com.belongi.mobile.feature.category.domain.model.CategoryNode
import com.belongi.mobile.feature.item.domain.model.ItemStats
import com.belongi.mobile.feature.item.domain.model.ItemSummary

data class HomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    @param:StringRes val loadErrorRes: Int? = null,
    val selectedCity: String? = null,
    val isLocationSheetOpen: Boolean = false,
    val isAdmin: Boolean = false,
    val stats: ItemStats = ItemStats(),
    val categories: List<CategoryNode> = emptyList(),
    val recentFound: List<ItemSummary> = emptyList(),
    val recentLost: List<ItemSummary> = emptyList(),
    val latestMyReport: ItemSummary? = null,
    val myTotalReportsCount: Long = 0L,
    val myPendingClaimsCount: Long = 0L,
    val myApprovedClaimsCount: Long = 0L
)
