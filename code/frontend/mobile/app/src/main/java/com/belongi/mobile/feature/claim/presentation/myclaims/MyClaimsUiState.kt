package com.belongi.mobile.feature.claim.presentation.myclaims

import androidx.annotation.StringRes
import com.belongi.mobile.feature.claim.domain.model.ClaimStatus
import com.belongi.mobile.feature.claim.domain.model.ClaimSummary

enum class MyClaimsFilter(val wireStatus: ClaimStatus?) {
    ALL(null),
    APPROVED(ClaimStatus.APPROVED),
    PENDING(ClaimStatus.PENDING),
    COMPLETED(ClaimStatus.COMPLETED),
    REJECTED(ClaimStatus.REJECTED)
}

data class MyClaimsUiState(
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    @param:StringRes val loadErrorRes: Int? = null,
    @param:StringRes val loadMoreErrorRes: Int? = null,
    val selectedFilter: MyClaimsFilter = MyClaimsFilter.ALL,
    val claims: List<ClaimSummary> = emptyList(),
    val currentPage: Int = 0,
    val hasNextPage: Boolean = false,
    val totalCount: Long = 0L,
    val pendingCount: Long = 0L,
    val approvedCount: Long = 0L,
    val completedCount: Long = 0L,
    val scrollToTopSignal: Int = 0
)
