package com.belongi.mobile.feature.admin.category.presentation

import androidx.annotation.StringRes
import com.belongi.mobile.feature.admin.category.domain.model.AdminCategory
import com.belongi.mobile.feature.admin.category.domain.model.AdminCategoryNode
import com.belongi.mobile.feature.admin.category.domain.model.CategoryFilter
import com.belongi.mobile.ui.components.AppBannerVariant

data class CategoryBannerMessage(
    @param:StringRes val messageRes: Int,
    val variant: AppBannerVariant = AppBannerVariant.ERROR
)

data class CategoryFormSheetState(
    val editingCategoryId: Long? = null,
    val name: String = "",
    val description: String = "",
    val parentId: Long? = null,
    val isActive: Boolean = true,
    val availableParents: List<AdminCategory> = emptyList(),
    @param:StringRes val nameErrorRes: Int? = null,
    @param:StringRes val descriptionErrorRes: Int? = null,
    @param:StringRes val formErrorRes: Int? = null,
    val isSaving: Boolean = false
) {
    val isEditing: Boolean get() = editingCategoryId != null
}

data class CategoryDeleteDialogState(
    val category: AdminCategory,
    val isBlocked: Boolean = false,
    val isSubmitting: Boolean = false,
    @param:StringRes val errorRes: Int? = null
)

data class AdminCategoriesUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val visibleNodes: List<AdminCategoryNode> = emptyList(),
    val currentPage: Int = 0,
    val hasNextPage: Boolean = false,
    val searchQuery: String = "",
    val selectedFilter: CategoryFilter = CategoryFilter.ALL,
    val expandedRootIds: Set<Long> = emptySet(),
    val revealedCategoryId: Long? = null,
    val totalCount: Int = 0,
    val activeCount: Int = 0,
    val inactiveCount: Int = 0,
    @param:StringRes val loadErrorRes: Int? = null,
    @param:StringRes val loadMoreErrorRes: Int? = null,
    val scrollToTopSignal: Int = 0,
    val banner: CategoryBannerMessage? = null,
    val formSheet: CategoryFormSheetState? = null,
    val deleteDialog: CategoryDeleteDialogState? = null
)
