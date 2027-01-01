package com.belongi.mobile.feature.claim.presentation.itemclaims

import androidx.annotation.StringRes
import com.belongi.mobile.feature.claim.domain.model.ClaimStatus
import com.belongi.mobile.feature.claim.domain.model.ClaimSummary

enum class ItemClaimsFilter(val wireStatus: ClaimStatus?) {
    ALL(null),
    PENDING(ClaimStatus.PENDING),
    APPROVED(ClaimStatus.APPROVED),
    COMPLETED(ClaimStatus.COMPLETED),
    REJECTED(ClaimStatus.REJECTED)
}

data class ItemClaimsUiState(
    val itemId: Long = 0L,
    val itemTitle: String = "",
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    @param:StringRes val loadErrorRes: Int? = null,
    @param:StringRes val loadMoreErrorRes: Int? = null,
    val selectedFilter: ItemClaimsFilter = ItemClaimsFilter.ALL,
    val claims: List<ClaimSummary> = emptyList(),
    val totalElements: Long = 0L,
    val currentPage: Int = 0,
    val hasNextPage: Boolean = false,
    val scrollToTopSignal: Int = 0
)
