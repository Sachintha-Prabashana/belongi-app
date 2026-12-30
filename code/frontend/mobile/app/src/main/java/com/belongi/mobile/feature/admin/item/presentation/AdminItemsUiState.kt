package com.belongi.mobile.feature.admin.item.presentation

import androidx.annotation.StringRes
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemSummary
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.ui.components.AppBannerVariant

enum class AdminItemsFilter(
    val type: ItemType? = null,
    val status: ItemStatus? = null
) {
    ALL,
    LOST(type = ItemType.LOST),
    FOUND(type = ItemType.FOUND),
    OPEN(status = ItemStatus.OPEN),
    CLOSED(status = ItemStatus.CLOSED),
    RESOLVED(status = ItemStatus.RESOLVED),
    REMOVED(status = ItemStatus.REMOVED)
}

data class AdminItemsBanner(
    @param:StringRes val messageRes: Int,
    val variant: AppBannerVariant
)

data class AdminItemsUiState(
    val searchQuery: String = "",
    val selectedFilter: AdminItemsFilter = AdminItemsFilter.ALL,
    val items: List<ItemSummary> = emptyList(),
    val totalElements: Long = 0L,
    val currentPage: Int = 0,
    val hasNextPage: Boolean = false,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val mutatingItemId: Long? = null,
    val pendingRemoveItem: ItemSummary? = null,
    val banner: AdminItemsBanner? = null,
    @param:StringRes val loadErrorRes: Int? = null,
    @param:StringRes val loadMoreErrorRes: Int? = null,
    val scrollToTopSignal: Int = 0
) {
    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() || selectedFilter != AdminItemsFilter.ALL
}
