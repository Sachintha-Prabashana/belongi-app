package com.belongi.mobile

import com.belongi.mobile.feature.auth.domain.model.AuthSessionStatus
import com.belongi.mobile.feature.auth.domain.model.AuthUser
import com.belongi.mobile.feature.auth.domain.repository.AuthRepository
import com.belongi.mobile.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import com.belongi.mobile.feature.category.domain.model.CategoryNode
import com.belongi.mobile.feature.category.domain.repository.CategoryRepository
import com.belongi.mobile.feature.category.domain.usecase.GetActiveCategoryTreeUseCase
import com.belongi.mobile.feature.claim.domain.model.ClaimAttachment
import com.belongi.mobile.feature.claim.domain.model.ClaimDetail
import com.belongi.mobile.feature.claim.domain.model.ClaimStatus
import com.belongi.mobile.feature.claim.domain.model.CreateClaimDraft
import com.belongi.mobile.feature.claim.domain.model.HandoverCode
import com.belongi.mobile.feature.claim.domain.model.MyClaimsPage
import com.belongi.mobile.feature.claim.domain.model.PagedClaims
import com.belongi.mobile.feature.claim.domain.repository.ClaimRepository
import com.belongi.mobile.feature.home.domain.usecase.GetHomeFeedUseCase
import com.belongi.mobile.feature.home.presentation.HomeViewModel
import com.belongi.mobile.feature.item.domain.model.CreateItemDraft
import com.belongi.mobile.feature.item.domain.model.ItemDetail
import com.belongi.mobile.feature.item.domain.model.ItemImage
import com.belongi.mobile.feature.item.domain.model.ItemStats
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemSummary
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.domain.model.MyItemsPage
import com.belongi.mobile.feature.item.domain.model.PagedItems
import com.belongi.mobile.feature.item.domain.model.UpdateItemDraft
import com.belongi.mobile.feature.item.domain.repository.ItemRepository
import com.belongi.mobile.feature.item.domain.usecase.GetExploreItemsUseCase
import com.belongi.mobile.feature.item.domain.usecase.GetMyItemsUseCase
import com.belongi.mobile.feature.item.presentation.explore.ExploreInitialFilter
import com.belongi.mobile.feature.item.presentation.explore.ExploreViewModel
import com.belongi.mobile.feature.item.presentation.myreports.MyReportsFilter
import com.belongi.mobile.feature.item.presentation.myreports.MyReportsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeExploreMyReportsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `homeViewModel loads aggregated snapshot and reloads when city filter changes`() = runTest {
        val itemRepo = FakeFeedItemRepository()
        val categoryRepo = FakeCategoryTreeRepository()
        val claimRepo = FakeHomeClaimRepository()
        val authRepo = FakeSessionAuthRepository(role = "USER")

        val viewModel = HomeViewModel(
            getHomeFeedUseCase = GetHomeFeedUseCase(itemRepo, categoryRepo, claimRepo),
            observeAuthSessionUseCase = ObserveAuthSessionUseCase(authRepo)
        )

        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(24L, viewModel.uiState.value.stats.openFoundCount)
        assertEquals(2, viewModel.uiState.value.categories.size)
        assertEquals(1, viewModel.uiState.value.recentFound.size)
        assertEquals(1, viewModel.uiState.value.recentLost.size)
        assertNotNull(viewModel.uiState.value.latestMyReport)
        assertEquals(1L, viewModel.uiState.value.myPendingClaimsCount)
        assertEquals(1L, viewModel.uiState.value.myApprovedClaimsCount)
        assertEquals(1, itemRepo.myItemsCalls)
        assertEquals(1, claimRepo.myClaimsCalls)

        viewModel.onOpenLocationSheet()
        assertTrue(viewModel.uiState.value.isLocationSheetOpen)

        viewModel.onCitySelected("Colombo 07")
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isLocationSheetOpen)
        assertEquals("Colombo 07", viewModel.uiState.value.selectedCity)
        assertEquals("Colombo 07", itemRepo.lastFeedCity)
    }

    @Test
    fun `homeViewModel skips myItems query when current user is ADMIN`() = runTest {
        val itemRepo = FakeFeedItemRepository()
        val categoryRepo = FakeCategoryTreeRepository()
        val claimRepo = FakeHomeClaimRepository()
        val authRepo = FakeSessionAuthRepository(role = "ADMIN")

        val viewModel = HomeViewModel(
            getHomeFeedUseCase = GetHomeFeedUseCase(itemRepo, categoryRepo, claimRepo),
            observeAuthSessionUseCase = ObserveAuthSessionUseCase(authRepo)
        )

        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isAdmin)
        assertNull(viewModel.uiState.value.latestMyReport)
        assertEquals(0, itemRepo.myItemsCalls)
        assertEquals(0, claimRepo.myClaimsCalls)
    }

    @Test
    fun `exploreViewModel applies initial filters, debounces search, toggles grid-list, paginates without duplicates, and clears filters`() = runTest {
        val itemRepo = FakeFeedItemRepository()
        val categoryRepo = FakeCategoryTreeRepository()
        val viewModel = ExploreViewModel(
            getExploreItemsUseCase = GetExploreItemsUseCase(itemRepo),
            getActiveCategoryTreeUseCase = GetActiveCategoryTreeUseCase(categoryRepo)
        )

        viewModel.initialize(
            ExploreInitialFilter(
                type = ItemType.FOUND,
                categoryId = 1L,
                city = "Colombo 07"
            )
        )
        advanceUntilIdle()

        assertEquals(ItemType.FOUND, viewModel.uiState.value.selectedType)
        assertEquals(1L, viewModel.uiState.value.selectedCategoryId)
        assertEquals("Colombo 07", viewModel.uiState.value.selectedCity)
        assertEquals(2, viewModel.uiState.value.items.size)
        assertTrue(viewModel.uiState.value.hasNextPage)

        // Load page 1 -> deduplicates overlapping ID 2 and appends ID 3
        viewModel.loadNextPage()
        advanceUntilIdle()
        assertEquals(listOf(1L, 2L, 3L), viewModel.uiState.value.items.map { it.id })
        assertFalse(viewModel.uiState.value.hasNextPage)

        // Toggle Grid -> List
        assertTrue(viewModel.uiState.value.isGridMode)
        viewModel.onToggleViewMode(false)
        assertFalse(viewModel.uiState.value.isGridMode)

        // Debounced search resets to page 0 after 300ms
        viewModel.onSearchQueryChanged("wallet")
        advanceTimeBy(350L)
        advanceUntilIdle()
        assertEquals("wallet", itemRepo.lastFeedQuery)

        // Clear all filters
        viewModel.onClearAllFilters()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.hasActiveFilters)
        assertNull(itemRepo.lastFeedCity)
    }

    @Test
    fun `myReportsViewModel loads 3-column counts, maps filter chips, and paginates next page`() = runTest {
        val itemRepo = FakeFeedItemRepository()
        val viewModel = MyReportsViewModel(
            getMyItemsUseCase = GetMyItemsUseCase(itemRepo)
        )

        advanceUntilIdle()
        assertEquals(4L, viewModel.uiState.value.totalCount)
        assertEquals(2L, viewModel.uiState.value.openCount)
        assertEquals(1L, viewModel.uiState.value.closedCount)
        assertEquals(1L, viewModel.uiState.value.resolvedCount)
        assertEquals(2, viewModel.uiState.value.items.size)

        // Paginate next page
        viewModel.loadNextPage()
        advanceUntilIdle()
        assertEquals(listOf(1L, 2L, 3L), viewModel.uiState.value.items.map { it.id })

        // Filter by CLOSED
        viewModel.onFilterSelected(MyReportsFilter.CLOSED)
        advanceUntilIdle()
        assertEquals(ItemStatus.CLOSED, itemRepo.lastMyStatus)
        assertNull(itemRepo.lastMyType)
    }

    private class FakeHomeClaimRepository : ClaimRepository {
        var myClaimsCalls = 0
        override suspend fun getMyClaims(page: Int, size: Int, status: ClaimStatus?): Result<MyClaimsPage> {
            myClaimsCalls++
            return Result.success(
                MyClaimsPage(
                    pagedClaims = PagedClaims(emptyList(), 0, size, 2L, 1, false),
                    totalCount = 3L,
                    pendingCount = 1L,
                    approvedCount = 1L,
                    completedCount = 1L
                )
            )
        }
        override suspend fun validateLocalAttachments(localUriStrings: List<String>, maxAllowedCount: Int): Result<Unit> = Result.success(Unit)
        override suspend fun createClaim(draft: CreateClaimDraft): Result<ClaimDetail> = error("Unused")
        override suspend fun uploadAttachments(claimId: Long, localUriStrings: List<String>): Result<List<ClaimAttachment>> = error("Unused")
        override suspend fun deleteAttachment(claimId: Long, attachmentId: Long): Result<Unit> = error("Unused")
        override suspend fun getClaimsForItem(itemId: Long, page: Int, size: Int, status: ClaimStatus?): Result<PagedClaims> = error("Unused")
        override suspend fun getClaimById(claimId: Long): Result<ClaimDetail> = error("Unused")
        override suspend fun reviewClaim(claimId: Long, decision: ClaimStatus, reviewNote: String?): Result<ClaimDetail> = error("Unused")
        override suspend fun generateHandoverCode(claimId: Long): Result<HandoverCode> = error("Unused")
        override suspend fun verifyHandover(claimId: Long, handoverCode: String): Result<ClaimDetail> = error("Unused")
        override suspend fun withdrawClaim(claimId: Long): Result<ClaimDetail> = error("Unused")
    }

    private class FakeCategoryTreeRepository : CategoryRepository {
        override suspend fun getActiveCategoryTree(forceRefresh: Boolean): Result<List<CategoryNode>> =
            Result.success(
                listOf(
                    CategoryNode(id = 1L, name = "Wallets"),
                    CategoryNode(id = 2L, name = "Keys")
                )
            )
    }

    private class FakeSessionAuthRepository(role: String) : AuthRepository {
        private val flow = MutableStateFlow<AuthSessionStatus>(
            AuthSessionStatus.Authenticated(
                AuthUser(id = 7L, fullName = "Sachin Prabash", email = "s@b.app", role = role)
            )
        )
        override fun observeSessionStatus(): Flow<AuthSessionStatus> = flow
        override suspend fun getRememberedEmail(): String = ""
        override suspend fun clearRememberedEmail() = Unit
        override suspend fun login(email: String, password: String, rememberMe: Boolean): Result<AuthUser> =
            error("Unused")
        override suspend fun register(
            fullName: String,
            email: String,
            password: String,
            confirmPassword: String,
            phoneNumber: String?
        ): Result<Unit> = error("Unused")
        override suspend fun logout() = Unit
    }

    private class FakeFeedItemRepository : ItemRepository {
        var myItemsCalls = 0
        var lastFeedCity: String? = null
        var lastFeedQuery: String? = null
        var lastMyType: ItemType? = null
        var lastMyStatus: ItemStatus? = null

        private fun sampleSummary(id: Long, type: ItemType = ItemType.FOUND) = ItemSummary(
            id = id,
            title = "Item $id",
            itemType = type,
            status = ItemStatus.OPEN,
            categoryId = 1L,
            categoryName = "Wallets",
            locationName = "Park",
            city = "Colombo 07",
            eventDate = "2026-12-30"
        )

        override suspend fun getItemsSummary(): Result<ItemStats> =
            Result.success(ItemStats(openFoundCount = 24, openLostCount = 18, resolvedCount = 312))

        override suspend fun getItemsFeed(
            page: Int,
            size: Int,
            type: ItemType?,
            categoryId: Long?,
            city: String?,
            query: String?
        ): Result<PagedItems> {
            lastFeedCity = city
            lastFeedQuery = query?.trim()?.takeIf { it.isNotEmpty() }

            if (size == 4) {
                return Result.success(
                    PagedItems(
                        items = listOf(sampleSummary(1L, type ?: ItemType.FOUND)),
                        page = 0,
                        size = 4,
                        totalElements = 1L,
                        totalPages = 1,
                        hasNext = false
                    )
                )
            }

            return if (page == 0) {
                Result.success(
                    PagedItems(
                        items = listOf(sampleSummary(1L), sampleSummary(2L)),
                        page = 0,
                        size = size,
                        totalElements = 3L,
                        totalPages = 2,
                        hasNext = true
                    )
                )
            } else {
                Result.success(
                    PagedItems(
                        items = listOf(sampleSummary(2L), sampleSummary(3L)),
                        page = 1,
                        size = size,
                        totalElements = 3L,
                        totalPages = 2,
                        hasNext = false
                    )
                )
            }
        }

        override suspend fun getMyItems(
            page: Int,
            size: Int,
            type: ItemType?,
            status: ItemStatus?
        ): Result<MyItemsPage> {
            myItemsCalls++
            lastMyType = type
            lastMyStatus = status
            val paged = if (page == 0) {
                PagedItems(
                    items = listOf(sampleSummary(1L, ItemType.LOST), sampleSummary(2L, ItemType.FOUND)),
                    page = 0,
                    size = size,
                    totalElements = 3L,
                    totalPages = 2,
                    hasNext = true
                )
            } else {
                PagedItems(
                    items = listOf(sampleSummary(2L, ItemType.FOUND), sampleSummary(3L, ItemType.LOST)),
                    page = 1,
                    size = size,
                    totalElements = 3L,
                    totalPages = 2,
                    hasNext = false
                )
            }
            return Result.success(
                MyItemsPage(
                    pagedItems = paged,
                    totalCount = 4L,
                    openCount = 2L,
                    closedCount = 1L,
                    resolvedCount = 1L
                )
            )
        }

        override suspend fun validateLocalImages(localUriStrings: List<String>, maxAllowedCount: Int): Result<Unit> =
            Result.success(Unit)
        override suspend fun createItem(draft: CreateItemDraft): Result<ItemDetail> = error("Unused")
        override suspend fun uploadItemImages(itemId: Long, localUriStrings: List<String>): Result<List<ItemImage>> =
            error("Unused")
        override suspend fun deleteItemImage(itemId: Long, imageId: Long): Result<Unit> = error("Unused")
        override suspend fun getItemById(id: Long): Result<ItemDetail> = error("Unused")
        override suspend fun updateItem(id: Long, draft: UpdateItemDraft): Result<ItemDetail> = error("Unused")
        override suspend fun updateItemStatus(id: Long, status: ItemStatus): Result<ItemDetail> = error("Unused")
        override suspend fun deleteItem(id: Long): Result<Unit> = error("Unused")
    }
}
