package com.belongi.mobile

import com.belongi.mobile.feature.admin.item.domain.repository.AdminItemRepository
import com.belongi.mobile.feature.admin.item.domain.usecase.GetAdminItemsPageUseCase
import com.belongi.mobile.feature.admin.item.domain.usecase.ModerateItemStatusUseCase
import com.belongi.mobile.feature.admin.item.presentation.AdminItemsFilter
import com.belongi.mobile.feature.admin.item.presentation.AdminItemsViewModel
import com.belongi.mobile.feature.item.domain.model.ItemDetail
import com.belongi.mobile.feature.item.domain.model.ItemReporter
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemSummary
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.domain.model.PagedItems
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class AdminItemsViewModelTest {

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
    fun `loads page 0 and appends page 1 without duplicates`() = runTest {
        val repo = FakeAdminItemRepository()
        val viewModel = AdminItemsViewModel(
            getAdminItemsPageUseCase = GetAdminItemsPageUseCase(repo),
            moderateItemStatusUseCase = ModerateItemStatusUseCase(repo)
        )

        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(listOf(1L, 2L), viewModel.uiState.value.items.map { it.id })
        assertTrue(viewModel.uiState.value.hasNextPage)

        viewModel.loadNextPage()
        advanceUntilIdle()
        assertEquals(listOf(1L, 2L, 3L), viewModel.uiState.value.items.map { it.id })
        assertFalse(viewModel.uiState.value.hasNextPage)
    }

    @Test
    fun `debounces search and maps filter chips to type and status`() = runTest {
        val repo = FakeAdminItemRepository()
        val viewModel = AdminItemsViewModel(
            getAdminItemsPageUseCase = GetAdminItemsPageUseCase(repo),
            moderateItemStatusUseCase = ModerateItemStatusUseCase(repo)
        )
        advanceUntilIdle()

        viewModel.onSearchQueryChanged("iphone")
        advanceTimeBy(350L)
        advanceUntilIdle()
        assertEquals("iphone", repo.lastQuery)

        viewModel.onFilterSelected(AdminItemsFilter.REMOVED)
        advanceUntilIdle()
        assertEquals(ItemStatus.REMOVED, repo.lastStatus)
        assertNull(repo.lastType)

        viewModel.onFilterSelected(AdminItemsFilter.LOST)
        advanceUntilIdle()
        assertEquals(ItemType.LOST, repo.lastType)
        assertNull(repo.lastStatus)
    }

    @Test
    fun `moderates OPEN to REMOVED via dialog and removes item when filtered by OPEN`() = runTest {
        val repo = FakeAdminItemRepository()
        val viewModel = AdminItemsViewModel(
            getAdminItemsPageUseCase = GetAdminItemsPageUseCase(repo),
            moderateItemStatusUseCase = ModerateItemStatusUseCase(repo)
        )
        advanceUntilIdle()

        viewModel.onFilterSelected(AdminItemsFilter.OPEN)
        advanceUntilIdle()

        val target = viewModel.uiState.value.items.first()
        viewModel.onRequestRemove(target)
        assertNotNull(viewModel.uiState.value.pendingRemoveItem)

        viewModel.onConfirmRemove()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.pendingRemoveItem)
        assertEquals(ItemStatus.REMOVED, repo.lastModeratedStatus)
        assertFalse(viewModel.uiState.value.items.any { it.id == target.id })
        assertNotNull(viewModel.uiState.value.banner)
    }

    @Test
    fun `restores REMOVED item back to OPEN inline when under ALL filter`() = runTest {
        val repo = FakeAdminItemRepository()
        val viewModel = AdminItemsViewModel(
            getAdminItemsPageUseCase = GetAdminItemsPageUseCase(repo),
            moderateItemStatusUseCase = ModerateItemStatusUseCase(repo)
        )
        advanceUntilIdle()

        viewModel.onModerateStatus(2L, ItemStatus.OPEN)
        advanceUntilIdle()

        val updated = viewModel.uiState.value.items.first { it.id == 2L }
        assertEquals(ItemStatus.OPEN, updated.status)
        assertNotNull(viewModel.uiState.value.banner)
    }

    private class FakeAdminItemRepository : AdminItemRepository {
        var lastQuery: String? = null
        var lastType: ItemType? = null
        var lastStatus: ItemStatus? = null
        var lastModeratedStatus: ItemStatus? = null

        private fun sampleSummary(id: Long, status: ItemStatus = ItemStatus.OPEN) = ItemSummary(
            id = id,
            title = "Item $id",
            itemType = ItemType.FOUND,
            status = status,
            categoryId = 1L,
            categoryName = "Electronics",
            locationName = "Colombo 03",
            city = "Colombo 03",
            eventDate = "2026-12-30"
        )

        override suspend fun getAdminItemsPage(
            page: Int,
            size: Int,
            type: ItemType?,
            status: ItemStatus?,
            query: String?
        ): Result<PagedItems> {
            lastType = type
            lastStatus = status
            lastQuery = query?.trim()?.takeIf { it.isNotEmpty() }

            return if (page == 0) {
                Result.success(
                    PagedItems(
                        items = listOf(
                            sampleSummary(1L, ItemStatus.OPEN),
                            sampleSummary(2L, ItemStatus.REMOVED)
                        ),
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
                        items = listOf(
                            sampleSummary(2L, ItemStatus.REMOVED),
                            sampleSummary(3L, ItemStatus.OPEN)
                        ),
                        page = 1,
                        size = size,
                        totalElements = 3L,
                        totalPages = 2,
                        hasNext = false
                    )
                )
            }
        }

        override suspend fun moderateItemStatus(id: Long, status: ItemStatus): Result<ItemDetail> {
            lastModeratedStatus = status
            return Result.success(
                ItemDetail(
                    id = id,
                    title = "Item $id",
                    description = "Details",
                    itemType = ItemType.FOUND,
                    status = status,
                    categoryId = 1L,
                    categoryName = "Electronics",
                    locationName = "Colombo 03",
                    city = "Colombo 03",
                    eventDate = "2026-12-30",
                    reporter = ItemReporter(id = 7L, fullName = "Sachin"),
                    isOwner = false
                )
            )
        }
    }
}
