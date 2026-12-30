package com.belongi.mobile.feature.item.presentation.myreports

import androidx.annotation.StringRes
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemSummary
import com.belongi.mobile.feature.item.domain.model.ItemType

enum class MyReportsFilter(
    val type: ItemType? = null,
    val status: ItemStatus? = null
) {
    ALL,
    LOST(type = ItemType.LOST),
    FOUND(type = ItemType.FOUND),
    OPEN(status = ItemStatus.OPEN),
    CLOSED(status = ItemStatus.CLOSED),
    RESOLVED(status = ItemStatus.RESOLVED)
}

data class MyReportsUiState(
    val selectedFilter: MyReportsFilter = MyReportsFilter.ALL,
    val items: List<ItemSummary> = emptyList(),
    val totalCount: Long = 0L,
    val openCount: Long = 0L,
    val closedCount: Long = 0L,
    val resolvedCount: Long = 0L,
    val currentPage: Int = 0,
    val hasNextPage: Boolean = false,
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    @param:StringRes val loadErrorRes: Int? = null,
    @param:StringRes val loadMoreErrorRes: Int? = null,
    val scrollToTopSignal: Int = 0
)
