package com.belongi.mobile.feature.item.presentation.explore

import androidx.annotation.StringRes
import com.belongi.mobile.feature.category.domain.model.CategoryNode
import com.belongi.mobile.feature.item.domain.model.ItemSummary
import com.belongi.mobile.feature.item.domain.model.ItemType

data class ExploreInitialFilter(
    val type: ItemType? = null,
    val categoryId: Long? = null,
    val city: String? = null,
    val query: String? = null
)

data class ExploreUiState(
    val searchQuery: String = "",
    val selectedType: ItemType? = null,
    val selectedCategoryId: Long? = null,
    val selectedCity: String? = null,
    val categories: List<CategoryNode> = emptyList(),
    val isGridMode: Boolean = true,
    val items: List<ItemSummary> = emptyList(),
    val totalElements: Long = 0L,
    val currentPage: Int = 0,
    val hasNextPage: Boolean = false,
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    @param:StringRes val loadErrorRes: Int? = null,
    @param:StringRes val loadMoreErrorRes: Int? = null,
    val isLocationSheetOpen: Boolean = false,
    val isCategorySheetOpen: Boolean = false,
    val scrollToTopSignal: Int = 0
) {
    val selectedCategoryName: String?
        get() = selectedCategoryId?.let { id ->
            categories.firstOrNull { it.id == id }?.name
        }

    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() ||
            selectedType != null ||
            selectedCategoryId != null ||
            selectedCity != null
}
