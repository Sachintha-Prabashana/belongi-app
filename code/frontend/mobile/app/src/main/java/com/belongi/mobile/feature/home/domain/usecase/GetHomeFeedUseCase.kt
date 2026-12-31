package com.belongi.mobile.feature.home.domain.usecase

import com.belongi.mobile.feature.category.domain.repository.CategoryRepository
import com.belongi.mobile.feature.claim.domain.repository.ClaimRepository
import com.belongi.mobile.feature.home.domain.model.HomeFeedSnapshot
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.domain.repository.ItemRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

class GetHomeFeedUseCase @Inject constructor(
    private val itemRepository: ItemRepository,
    private val categoryRepository: CategoryRepository,
    private val claimRepository: ClaimRepository
) {
    suspend operator fun invoke(
        city: String? = null,
        includeMyLatestReport: Boolean = true,
        forceRefreshCategories: Boolean = false
    ): Result<HomeFeedSnapshot> = coroutineScope {
        val summaryDeferred = async { itemRepository.getItemsSummary() }
        val categoriesDeferred = async {
            categoryRepository.getActiveCategoryTree(forceRefresh = forceRefreshCategories)
        }
        val recentFoundDeferred = async {
            itemRepository.getItemsFeed(
                page = 0,
                size = HOME_SECTION_SIZE,
                type = ItemType.FOUND,
                city = city
            )
        }
        val recentLostDeferred = async {
            itemRepository.getItemsFeed(
                page = 0,
                size = HOME_SECTION_SIZE,
                type = ItemType.LOST,
                city = city
            )
        }
        val myItemsDeferred = if (includeMyLatestReport) {
            async { itemRepository.getMyItems(page = 0, size = 1) }
        } else {
            null
        }
        val myClaimsDeferred = if (includeMyLatestReport) {
            async { claimRepository.getMyClaims(page = 0, size = 1) }
        } else {
            null
        }

        val stats = summaryDeferred.await()
            .getOrElse { return@coroutineScope Result.failure(it) }
        val recentFound = recentFoundDeferred.await()
            .getOrElse { return@coroutineScope Result.failure(it) }
        val recentLost = recentLostDeferred.await()
            .getOrElse { return@coroutineScope Result.failure(it) }

        val categories = categoriesDeferred.await().getOrDefault(emptyList())
        val myPage = myItemsDeferred?.await()?.getOrNull()
        val myClaims = myClaimsDeferred?.await()?.getOrNull()

        Result.success(
            HomeFeedSnapshot(
                stats = stats,
                categories = categories,
                recentFound = recentFound.items,
                recentLost = recentLost.items,
                latestMyReport = myPage?.pagedItems?.items?.firstOrNull(),
                myTotalReportsCount = myPage?.totalCount ?: 0L,
                myPendingClaimsCount = myClaims?.pendingCount ?: 0L,
                myApprovedClaimsCount = myClaims?.approvedCount ?: 0L
            )
        )
    }

    companion object {
        const val HOME_SECTION_SIZE = 4
    }
}
