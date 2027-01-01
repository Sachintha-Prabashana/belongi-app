package com.belongi.mobile.feature.home.domain.model

import com.belongi.mobile.feature.category.domain.model.CategoryNode
import com.belongi.mobile.feature.item.domain.model.ItemStats
import com.belongi.mobile.feature.item.domain.model.ItemSummary

/**
 * Aggregated Home Dashboard domain model.
 * Scales cleanly in future phases (e.g., pendingClaimsCount, unreadNotificationsCount,
 * activeBroadcast, or v2 AI match suggestions) without coupling feature/item to other domains.
 */
data class HomeFeedSnapshot(
    val stats: ItemStats,
    val categories: List<CategoryNode>,
    val recentFound: List<ItemSummary>,
    val recentLost: List<ItemSummary>,
    val latestMyReport: ItemSummary?,
    val myTotalReportsCount: Long,
    val myPendingClaimsCount: Long = 0L,
    val myApprovedClaimsCount: Long = 0L
)
