package com.belongi.mobile

import com.belongi.mobile.feature.item.data.remote.dto.ItemDetailResponseDto
import com.belongi.mobile.feature.item.data.remote.dto.ItemReporterResponseDto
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
import com.belongi.mobile.feature.item.domain.usecase.ItemDateError
import com.belongi.mobile.feature.item.domain.usecase.ItemTitleError
import com.belongi.mobile.feature.item.domain.usecase.SubmitItemReportOutcome
import com.belongi.mobile.feature.item.domain.usecase.SubmitItemReportUseCase
import com.belongi.mobile.feature.item.domain.usecase.SubmitStage
import com.belongi.mobile.feature.item.domain.usecase.ValidateItemReportInputUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ItemDomainTest {

    private val validateUseCase = ValidateItemReportInputUseCase()
    private val fixedToday = LocalDate.of(2026, 12, 30)

    @Test
    fun `validateItemReportInput passes valid input and rejects future dates or photo overflow`() {
        val valid = validateUseCase(
            title = "Black leather wallet",
            description = "Lost near main library entrance",
            categoryId = 2L,
            locationName = "Main Library",
            city = "Colombo 07",
            eventDate = fixedToday,
            contactPhone = "+94771234567",
            totalPhotoCount = 4,
            today = fixedToday
        )
        assertTrue(valid.isValid)

        val invalid = validateUseCase(
            title = "   ",
            description = "Valid description",
            categoryId = null,
            locationName = "Main Library",
            city = "Colombo 07",
            eventDate = fixedToday.plusDays(1),
            contactPhone = "",
            totalPhotoCount = 5,
            today = fixedToday
        )
        assertFalse(invalid.isValid)
        assertEquals(ItemTitleError.REQUIRED, invalid.titleError)
        assertTrue(invalid.isCategoryMissing)
        assertEquals(ItemDateError.IN_FUTURE, invalid.dateError)
        assertTrue(invalid.isPhotoCountExceeded)
    }

    @Test
    fun `submitItemReport blocks POST items when local photo pre-validation fails`() = runTest {
        val fakeRepo = FakeItemRepository().apply {
            validateImagesError = ItemDomainException(ItemFailure.PHOTO_TOO_LARGE)
        }
        val submitUseCase = SubmitItemReportUseCase(fakeRepo)

        val outcome = submitUseCase(
            draft = sampleDraft(),
            localPhotoUris = listOf("content://media/picker/1")
        )

        assertEquals(SubmitItemReportOutcome.Failure(ItemFailure.PHOTO_TOO_LARGE), outcome)
        assertEquals(0, fakeRepo.createCalls)
        assertEquals(0, fakeRepo.uploadCalls)
    }

    @Test
    fun `submitItemReport handles partial photo failure and duplicate-safe retry without re-creating item`() = runTest {
        val fakeRepo = FakeItemRepository().apply {
            failNextUpload = true
        }
        val submitUseCase = SubmitItemReportUseCase(fakeRepo)
        val stages = mutableListOf<SubmitStage>()

        // First attempt: item 101 created, R2 photo upload fails due to network drop
        val firstOutcome = submitUseCase(
            draft = sampleDraft(),
            localPhotoUris = listOf("content://media/picker/1", "content://media/picker/2"),
            onStageChanged = { stages.add(it) }
        )

        assertTrue(firstOutcome is SubmitItemReportOutcome.PartialPhotoFailure)
        val partial = firstOutcome as SubmitItemReportOutcome.PartialPhotoFailure
        assertEquals(101L, partial.createdItem.id)
        assertEquals(ItemFailure.NETWORK, partial.failure)
        assertEquals(1, fakeRepo.createCalls)
        assertEquals(1, fakeRepo.uploadCalls)
        assertEquals(listOf(SubmitStage.SAVING_DETAILS, SubmitStage.UPLOADING_PHOTOS), stages)

        // Retry with cached createdItem: skips POST /items (createCalls stays 1) and uploads photos
        val retryOutcome = submitUseCase(
            draft = sampleDraft(),
            localPhotoUris = listOf("content://media/picker/1", "content://media/picker/2"),
            existingCreatedItem = partial.createdItem
        )

        assertTrue(retryOutcome is SubmitItemReportOutcome.Success)
        val success = retryOutcome as SubmitItemReportOutcome.Success
        assertEquals(101L, success.item.id)
        assertEquals(2, success.item.images.size)
        assertEquals(1, fakeRepo.createCalls)
        assertEquals(1, fakeRepo.updateCalls)
        assertEquals(2, fakeRepo.uploadCalls)
    }

    @Test
    fun `itemDetailResponseDto maps isOwner cleanly`() {
        val dto = ItemDetailResponseDto(
            id = 55L,
            title = "Silver key set",
            description = "3 keys on blue ring",
            itemType = "FOUND",
            status = "OPEN",
            categoryId = 3L,
            categoryName = "Keys",
            locationName = "Galle Face",
            city = "Colombo 03",
            eventDate = "2026-12-29",
            reporter = ItemReporterResponseDto(id = 7L, fullName = "Sachin Prabash"),
            isOwner = true
        )
        val domain = dto.toDomain()
        assertTrue(domain.isOwner)
        assertEquals("SP", domain.reporter.initials)
        assertEquals(ItemType.FOUND, domain.itemType)
    }

    private fun sampleDraft() = CreateItemDraft(
        categoryId = 1L,
        title = "Black leather wallet",
        description = "Lost near library",
        itemType = ItemType.LOST,
        locationName = "Main Library",
        city = "Colombo 07",
        eventDate = fixedToday
    )

    private class FakeItemRepository : ItemRepository {
        var validateImagesError: Throwable? = null
        var failNextUpload: Boolean = false
        var createCalls: Int = 0
        var updateCalls: Int = 0
        var uploadCalls: Int = 0

        private val baseItem = ItemDetail(
            id = 101L,
            title = "Black leather wallet",
            description = "Lost near library",
            itemType = ItemType.LOST,
            status = ItemStatus.OPEN,
            categoryId = 1L,
            categoryName = "Wallets",
            locationName = "Main Library",
            city = "Colombo 07",
            eventDate = "2026-12-30",
            reporter = ItemReporter(id = 7L, fullName = "Sachin Prabash"),
            isOwner = true
        )

        override suspend fun validateLocalImages(
            localUriStrings: List<String>,
            maxAllowedCount: Int
        ): Result<Unit> =
            validateImagesError?.let { Result.failure(it) } ?: Result.success(Unit)

        override suspend fun createItem(draft: CreateItemDraft): Result<ItemDetail> {
            createCalls++
            return Result.success(baseItem)
        }

        override suspend fun updateItem(id: Long, draft: UpdateItemDraft): Result<ItemDetail> {
            updateCalls++
            return Result.success(baseItem.copy(id = id, title = draft.title))
        }

        override suspend fun uploadItemImages(
            itemId: Long,
            localUriStrings: List<String>
        ): Result<List<ItemImage>> {
            uploadCalls++
            if (failNextUpload) {
                failNextUpload = false
                return Result.failure(ItemDomainException(ItemFailure.NETWORK))
            }
            return Result.success(
                localUriStrings.mapIndexed { idx, _ ->
                    ItemImage(
                        id = (idx + 1).toLong(),
                        imageUrl = "https://cdn.belongi.app/items/$itemId/$idx.jpg",
                        displayOrder = idx
                    )
                }
            )
        }

        override suspend fun deleteItemImage(itemId: Long, imageId: Long): Result<Unit> =
            Result.success(Unit)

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

        override suspend fun getItemById(id: Long): Result<ItemDetail> = Result.success(baseItem)
        override suspend fun updateItemStatus(id: Long, status: ItemStatus): Result<ItemDetail> =
            error("Unused")

        override suspend fun deleteItem(id: Long): Result<Unit> = Result.success(Unit)
    }
}
