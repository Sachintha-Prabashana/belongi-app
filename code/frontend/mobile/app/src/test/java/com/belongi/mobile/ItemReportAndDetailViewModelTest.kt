package com.belongi.mobile

import com.belongi.mobile.feature.category.domain.model.CategoryNode
import com.belongi.mobile.feature.category.domain.repository.CategoryRepository
import com.belongi.mobile.feature.category.domain.usecase.GetActiveCategoryTreeUseCase
import com.belongi.mobile.feature.item.domain.model.CreateItemDraft
import com.belongi.mobile.feature.item.domain.model.ItemDetail
import com.belongi.mobile.feature.item.domain.model.ItemDomainException
import com.belongi.mobile.feature.item.domain.model.ItemFailure
import com.belongi.mobile.feature.item.domain.model.ItemImage
import com.belongi.mobile.feature.item.domain.model.ItemReporter
import com.belongi.mobile.feature.item.domain.model.ItemStats
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.domain.model.MyItemsPage
import com.belongi.mobile.feature.item.domain.model.PagedItems
import com.belongi.mobile.feature.item.domain.model.UpdateItemDraft
import com.belongi.mobile.feature.item.domain.repository.ItemRepository
import com.belongi.mobile.feature.item.domain.usecase.DeleteItemUseCase
import com.belongi.mobile.feature.item.domain.usecase.GetItemDetailUseCase
import com.belongi.mobile.feature.item.domain.usecase.SubmitItemReportUseCase
import com.belongi.mobile.feature.item.domain.usecase.UpdateItemReportUseCase
import com.belongi.mobile.feature.item.domain.usecase.UpdateItemStatusUseCase
import com.belongi.mobile.feature.item.domain.usecase.ValidateItemReportInputUseCase
import com.belongi.mobile.feature.item.presentation.detail.ItemDetailEvent
import com.belongi.mobile.feature.item.presentation.detail.ItemDetailViewModel
import com.belongi.mobile.feature.item.presentation.report.ReportFormMode
import com.belongi.mobile.feature.item.presentation.report.ReportItemEvent
import com.belongi.mobile.feature.item.presentation.report.ReportItemViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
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
class ItemReportAndDetailViewModelTest {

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
    fun `reportItemViewModel validates, recovers partial photo upload failure, and transitions to submitted state`() = runTest {
        val itemRepo = FakeReportDetailItemRepository().apply {
            failNextUpload = true
        }
        val viewModel = buildReportViewModel(itemRepo)

        viewModel.initialize(ReportFormMode.Create(ItemType.FOUND))
        advanceUntilIdle()
        assertEquals(ItemType.FOUND, viewModel.uiState.value.itemType)
        assertEquals(1, viewModel.uiState.value.categories.size)

        // Empty submit shows inline field errors
        viewModel.onSubmitClicked()
        assertNotNull(viewModel.uiState.value.titleErrorRes)
        assertNotNull(viewModel.uiState.value.categoryErrorRes)

        // Fill form + 1 photo
        viewModel.onTitleChanged("Blue backpack")
        viewModel.onDescriptionChanged("Found near campus cafe")
        viewModel.onCategorySelected(1L, "Bags")
        viewModel.onLocationChanged("Campus Cafe")
        viewModel.onCityChanged("Colombo 07")
        viewModel.onPhotosPicked(listOf("content://media/picker/photo1"))

        // First submit: item created (101), photo upload fails -> partialCreatedItem cached
        viewModel.onSubmitClicked()
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.partialCreatedItem)
        assertNull(viewModel.uiState.value.submittedItem)
        assertEquals(1, itemRepo.createCalls)

        // Retry submit: reuses partialCreatedItem (createCalls stays 1) and completes!
        viewModel.onSubmitClicked()
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.partialCreatedItem)
        assertNotNull(viewModel.uiState.value.submittedItem)
        assertEquals(1, itemRepo.createCalls)
        assertEquals(1, viewModel.uiState.value.submittedItem?.images?.size)
    }

    @Test
    fun `reportItemViewModel edit mode preloads item, deletes removed R2 image, and emits EditCompleted`() = runTest {
        val itemRepo = FakeReportDetailItemRepository()
        val viewModel = buildReportViewModel(itemRepo)

        viewModel.initialize(ReportFormMode.Edit(101L))
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isEditMode)
        assertEquals("Black leather wallet", viewModel.uiState.value.title)
        assertEquals(1, viewModel.uiState.value.existingRemotePhotos.size)

        viewModel.onTitleChanged("Black leather wallet (updated)")
        viewModel.onRemovePhotoSlot("${ReportItemViewModel.REMOTE_SLOT_PREFIX}500")
        viewModel.onSubmitClicked()
        advanceUntilIdle()

        assertEquals(listOf(500L), itemRepo.deletedImageIds)
        assertEquals(ReportItemEvent.EditCompleted(101L), viewModel.events.first())
    }

    @Test
    fun `itemDetailViewModel loads detail, toggles OPEN to CLOSED, and deletes item`() = runTest {
        val itemRepo = FakeReportDetailItemRepository()
        val viewModel = ItemDetailViewModel(
            getItemDetailUseCase = GetItemDetailUseCase(itemRepo),
            updateItemStatusUseCase = UpdateItemStatusUseCase(itemRepo),
            deleteItemUseCase = DeleteItemUseCase(itemRepo)
        )

        viewModel.loadItem(101L)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(ItemStatus.OPEN, viewModel.uiState.value.item?.status)

        // Toggle OPEN -> CLOSED
        viewModel.onToggleStatusClicked()
        advanceUntilIdle()
        assertEquals(ItemStatus.CLOSED, viewModel.uiState.value.item?.status)
        assertNotNull(viewModel.uiState.value.successBannerRes)

        // Request & confirm delete
        viewModel.onRequestDelete()
        assertTrue(viewModel.uiState.value.isDeleteDialogVisible)
        viewModel.onConfirmDelete()
        advanceUntilIdle()
        assertTrue(itemRepo.deletedItem)
        assertEquals(ItemDetailEvent.ItemDeleted, viewModel.events.first())
    }

    private fun buildReportViewModel(itemRepo: ItemRepository): ReportItemViewModel {
        val categoryRepo = object : CategoryRepository {
            override suspend fun getActiveCategoryTree(forceRefresh: Boolean): Result<List<CategoryNode>> =
                Result.success(listOf(CategoryNode(id = 1L, name = "Bags")))
        }
        return ReportItemViewModel(
            getActiveCategoryTreeUseCase = GetActiveCategoryTreeUseCase(categoryRepo),
            getItemDetailUseCase = GetItemDetailUseCase(itemRepo),
            validateItemReportInputUseCase = ValidateItemReportInputUseCase(),
            submitItemReportUseCase = SubmitItemReportUseCase(itemRepo),
            updateItemReportUseCase = UpdateItemReportUseCase(itemRepo)
        )
    }

    private class FakeReportDetailItemRepository : ItemRepository {
        var failNextUpload = false
        var createCalls = 0
        val deletedImageIds = mutableListOf<Long>()
        var deletedItem = false

        private var storedItem = ItemDetail(
            id = 101L,
            title = "Black leather wallet",
            description = "Lost near park",
            itemType = ItemType.LOST,
            status = ItemStatus.OPEN,
            categoryId = 1L,
            categoryName = "Wallets",
            locationName = "City Park",
            city = "Colombo 07",
            eventDate = "2026-12-30",
            images = listOf(
                ItemImage(id = 500L, imageUrl = "https://cdn.belongi.app/1.jpg", displayOrder = 0)
            ),
            reporter = ItemReporter(id = 7L, fullName = "Sachin Prabash"),
            isOwner = true
        )

        override suspend fun validateLocalImages(
            localUriStrings: List<String>,
            maxAllowedCount: Int
        ): Result<Unit> = Result.success(Unit)

        override suspend fun createItem(draft: CreateItemDraft): Result<ItemDetail> {
            createCalls++
            storedItem = storedItem.copy(
                title = draft.title,
                itemType = draft.itemType,
                images = emptyList()
            )
            return Result.success(storedItem)
        }

        override suspend fun updateItem(id: Long, draft: UpdateItemDraft): Result<ItemDetail> {
            storedItem = storedItem.copy(title = draft.title)
            return Result.success(storedItem)
        }

        override suspend fun uploadItemImages(
            itemId: Long,
            localUriStrings: List<String>
        ): Result<List<ItemImage>> {
            if (failNextUpload) {
                failNextUpload = false
                return Result.failure(ItemDomainException(ItemFailure.NETWORK))
            }
            val uploaded = localUriStrings.mapIndexed { i, _ ->
                ItemImage(id = (600 + i).toLong(), imageUrl = "https://cdn.belongi.app/$i.jpg", displayOrder = i)
            }
            storedItem = storedItem.copy(images = uploaded)
            return Result.success(uploaded)
        }

        override suspend fun deleteItemImage(itemId: Long, imageId: Long): Result<Unit> {
            deletedImageIds.add(imageId)
            storedItem = storedItem.copy(images = storedItem.images.filterNot { it.id == imageId })
            return Result.success(Unit)
        }

        override suspend fun getItemById(id: Long): Result<ItemDetail> = Result.success(storedItem)

        override suspend fun updateItemStatus(id: Long, status: ItemStatus): Result<ItemDetail> {
            storedItem = storedItem.copy(status = status)
            return Result.success(storedItem)
        }

        override suspend fun deleteItem(id: Long): Result<Unit> {
            deletedItem = true
            return Result.success(Unit)
        }

        override suspend fun getItemsFeed(
            page: Int,
            size: Int,
            type: ItemType?,
            categoryId: Long?,
            city: String?,
            query: String?
        ): Result<PagedItems> = error("Unused")

        override suspend fun getItemsSummary(): Result<ItemStats> = error("Unused")
        override suspend fun getMyItems(
            page: Int,
            size: Int,
            type: ItemType?,
            status: ItemStatus?
        ): Result<MyItemsPage> = error("Unused")
    }
}
