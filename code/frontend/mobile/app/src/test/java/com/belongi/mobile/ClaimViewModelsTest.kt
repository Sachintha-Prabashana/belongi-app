package com.belongi.mobile

import com.belongi.mobile.feature.claim.domain.model.ClaimAttachment
import com.belongi.mobile.feature.claim.domain.model.ClaimDetail
import com.belongi.mobile.feature.claim.domain.model.ClaimDomainException
import com.belongi.mobile.feature.claim.domain.model.ClaimFailure
import com.belongi.mobile.feature.claim.domain.model.ClaimItemPreview
import com.belongi.mobile.feature.claim.domain.model.ClaimParty
import com.belongi.mobile.feature.claim.domain.model.ClaimStatus
import com.belongi.mobile.feature.claim.domain.model.ClaimSummary
import com.belongi.mobile.feature.claim.domain.model.CreateClaimDraft
import com.belongi.mobile.feature.claim.domain.model.HandoverCode
import com.belongi.mobile.feature.claim.domain.model.MyClaimsPage
import com.belongi.mobile.feature.claim.domain.model.OwnershipProofType
import com.belongi.mobile.feature.claim.domain.model.PagedClaims
import com.belongi.mobile.feature.claim.domain.repository.ClaimRepository
import com.belongi.mobile.feature.claim.domain.usecase.CreateClaimUseCase
import com.belongi.mobile.feature.claim.domain.usecase.DeleteClaimAttachmentUseCase
import com.belongi.mobile.feature.claim.domain.usecase.GenerateHandoverCodeUseCase
import com.belongi.mobile.feature.claim.domain.usecase.GetClaimDetailUseCase
import com.belongi.mobile.feature.claim.domain.usecase.GetItemClaimsUseCase
import com.belongi.mobile.feature.claim.domain.usecase.GetMyClaimsUseCase
import com.belongi.mobile.feature.claim.domain.usecase.ReviewClaimUseCase
import com.belongi.mobile.feature.claim.domain.usecase.UploadClaimAttachmentsUseCase
import com.belongi.mobile.feature.claim.domain.usecase.ValidateClaimAttachmentsUseCase
import com.belongi.mobile.feature.claim.domain.usecase.VerifyHandoverUseCase
import com.belongi.mobile.feature.claim.domain.usecase.WithdrawClaimUseCase
import com.belongi.mobile.feature.claim.presentation.detail.ClaimDetailViewModel
import com.belongi.mobile.feature.claim.presentation.itemclaims.ItemClaimsFilter
import com.belongi.mobile.feature.claim.presentation.itemclaims.ItemClaimsViewModel
import com.belongi.mobile.feature.claim.presentation.myclaims.MyClaimsFilter
import com.belongi.mobile.feature.claim.presentation.myclaims.MyClaimsViewModel
import com.belongi.mobile.feature.claim.presentation.submit.SubmitClaimEvent
import com.belongi.mobile.feature.claim.presentation.submit.SubmitClaimViewModel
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
import com.belongi.mobile.feature.item.domain.usecase.GetMyItemsUseCase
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
class ClaimViewModelsTest {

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
    fun `submitClaimViewModel validates fields, links open lost report, and retries failed attachment upload without duplicate createClaim`() = runTest {
        val claimRepo = FakeClaimRepository().apply { failNextUpload = true }
        val itemRepo = FakeOpenLostItemRepository()
        val viewModel = SubmitClaimViewModel(
            createClaimUseCase = CreateClaimUseCase(claimRepo),
            uploadClaimAttachmentsUseCase = UploadClaimAttachmentsUseCase(claimRepo),
            validateClaimAttachmentsUseCase = ValidateClaimAttachmentsUseCase(claimRepo),
            getMyItemsUseCase = GetMyItemsUseCase(itemRepo)
        )

        viewModel.initialize(101L, "Black leather wallet", "Colombo 07")
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.linkableLostReports.size)

        // Blank submit triggers inline errors
        viewModel.onSubmitClicked()
        assertNotNull(viewModel.uiState.value.identifyingDetailsErrorRes)
        assertNotNull(viewModel.uiState.value.descriptionErrorRes)

        // Fill valid proof + link lost report + pick 1 proof photo
        viewModel.onProofTypeSelected(OwnershipProofType.RECEIPT)
        viewModel.onIdentifyingDetailsChanged("2 cm scratch near inner fold & card ending 4821")
        viewModel.onDescriptionChanged("Dropped near fountain bench at 5:15 PM")
        viewModel.onLinkedLostReportSelected(201L)
        viewModel.onPhotosPicked(listOf("content://media/picker/proof1"))

        // First submit: createClaim succeeds (1042L), attachment upload fails -> caches createdClaimId
        viewModel.onSubmitClicked()
        advanceUntilIdle()
        assertEquals(1, claimRepo.createCalls)
        assertEquals(1042L, viewModel.uiState.value.createdClaimId)
        assertTrue(viewModel.uiState.value.isPartialUploadFailure)
        assertEquals(201L, claimRepo.lastCreatedDraft?.lostItemId)

        // Second submit: retries ONLY uploadAttachments (createCalls stays 1) and emits ClaimSubmitted!
        viewModel.onSubmitClicked()
        advanceUntilIdle()
        assertEquals(1, claimRepo.createCalls)
        assertFalse(viewModel.uiState.value.isPartialUploadFailure)
        assertEquals(SubmitClaimEvent.ClaimSubmitted(1042L), viewModel.events.first())
    }

    @Test
    fun `claimDetailViewModel approves claim, generates 6-digit pickup OTP, handles invalid OTP, and completes handover`() = runTest {
        val claimRepo = FakeClaimRepository()
        val viewModel = ClaimDetailViewModel(
            getClaimDetailUseCase = GetClaimDetailUseCase(claimRepo),
            reviewClaimUseCase = ReviewClaimUseCase(claimRepo),
            generateHandoverCodeUseCase = GenerateHandoverCodeUseCase(claimRepo),
            verifyHandoverUseCase = VerifyHandoverUseCase(claimRepo),
            withdrawClaimUseCase = WithdrawClaimUseCase(claimRepo),
            deleteClaimAttachmentUseCase = DeleteClaimAttachmentUseCase(claimRepo)
        )

        viewModel.loadClaim(1042L)
        advanceUntilIdle()
        assertEquals(ClaimStatus.PENDING, viewModel.uiState.value.claim?.status)

        // Finder approves with note
        viewModel.onReviewNoteChanged("Meet at park security office")
        viewModel.onSubmitReview(ClaimStatus.APPROVED)
        advanceUntilIdle()
        assertEquals(ClaimStatus.APPROVED, viewModel.uiState.value.claim?.status)
        assertTrue(viewModel.uiState.value.hasMutatedState)

        // Claimant generates 6-digit pickup code
        viewModel.onGenerateHandoverCodeClicked()
        advanceUntilIdle()
        assertEquals("482915", viewModel.uiState.value.generatedPlaintextOtp)

        // Finder enters short OTP -> inline length validation error
        viewModel.onOtpInputChanged("482")
        viewModel.onConfirmHandoverClicked()
        assertNotNull(viewModel.uiState.value.otpErrorRes)

        // Finder enters wrong 6-digit OTP -> inline OTP_INVALID error
        viewModel.onOtpInputChanged("000000")
        viewModel.onConfirmHandoverClicked()
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.otpErrorRes)
        assertEquals(ClaimStatus.APPROVED, viewModel.uiState.value.claim?.status)

        // Finder enters valid 6-digit OTP -> transitions to COMPLETED & item RESOLVED!
        viewModel.onOtpInputChanged("482915")
        viewModel.onConfirmHandoverClicked()
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.otpErrorRes)
        assertEquals(ClaimStatus.COMPLETED, viewModel.uiState.value.claim?.status)
        assertEquals(ItemStatus.RESOLVED, viewModel.uiState.value.claim?.item?.status)
    }

    @Test
    fun `claimDetailViewModel withdraws active claim and clears generated OTP`() = runTest {
        val claimRepo = FakeClaimRepository()
        val viewModel = ClaimDetailViewModel(
            getClaimDetailUseCase = GetClaimDetailUseCase(claimRepo),
            reviewClaimUseCase = ReviewClaimUseCase(claimRepo),
            generateHandoverCodeUseCase = GenerateHandoverCodeUseCase(claimRepo),
            verifyHandoverUseCase = VerifyHandoverUseCase(claimRepo),
            withdrawClaimUseCase = WithdrawClaimUseCase(claimRepo),
            deleteClaimAttachmentUseCase = DeleteClaimAttachmentUseCase(claimRepo)
        )

        viewModel.loadClaim(1042L)
        advanceUntilIdle()
        viewModel.onRequestWithdraw()
        assertTrue(viewModel.uiState.value.isWithdrawDialogVisible)
        viewModel.onConfirmWithdraw()
        advanceUntilIdle()

        assertEquals(ClaimStatus.WITHDRAWN, viewModel.uiState.value.claim?.status)
        assertNull(viewModel.uiState.value.generatedPlaintextOtp)
    }

    @Test
    fun `myClaimsViewModel and itemClaimsViewModel load stats, filter by status, and paginate`() = runTest {
        val claimRepo = FakeClaimRepository()
        val myClaimsVm = MyClaimsViewModel(GetMyClaimsUseCase(claimRepo))
        advanceUntilIdle()

        assertEquals(3L, myClaimsVm.uiState.value.totalCount)
        assertEquals(1L, myClaimsVm.uiState.value.approvedCount)
        assertEquals(2, myClaimsVm.uiState.value.claims.size)
        assertTrue(myClaimsVm.uiState.value.hasNextPage)

        myClaimsVm.loadNextPage()
        advanceUntilIdle()
        assertEquals(listOf(1042L, 1048L, 1019L), myClaimsVm.uiState.value.claims.map { it.id })

        myClaimsVm.onFilterSelected(MyClaimsFilter.APPROVED)
        advanceUntilIdle()
        assertEquals(ClaimStatus.APPROVED, claimRepo.lastMyStatusFilter)

        val itemClaimsVm = ItemClaimsViewModel(GetItemClaimsUseCase(claimRepo))
        itemClaimsVm.initialize(101L, "Black leather wallet")
        advanceUntilIdle()
        assertEquals(3L, itemClaimsVm.uiState.value.totalElements)
        itemClaimsVm.onFilterSelected(ItemClaimsFilter.PENDING)
        advanceUntilIdle()
        assertEquals(ClaimStatus.PENDING, claimRepo.lastItemStatusFilter)
    }

    private class FakeOpenLostItemRepository : ItemRepository {
        override suspend fun getMyItems(page: Int, size: Int, type: ItemType?, status: ItemStatus?): Result<MyItemsPage> {
            val item = ItemSummary(
                id = 201L,
                title = "My lost black wallet",
                itemType = ItemType.LOST,
                status = ItemStatus.OPEN,
                categoryId = 1L,
                categoryName = "Wallets",
                locationName = "Park",
                city = "Colombo 07",
                eventDate = "2026-12-30"
            )
            return Result.success(
                MyItemsPage(
                    pagedItems = PagedItems(listOf(item), 0, size, 1L, 1, false),
                    totalCount = 1L,
                    openCount = 1L,
                    resolvedCount = 0L,
                    closedCount = 0L
                )
            )
        }
        override suspend fun validateLocalImages(localUriStrings: List<String>, maxAllowedCount: Int): Result<Unit> = Result.success(Unit)
        override suspend fun createItem(draft: CreateItemDraft): Result<ItemDetail> = error("Unused")
        override suspend fun uploadItemImages(itemId: Long, localUriStrings: List<String>): Result<List<ItemImage>> = error("Unused")
        override suspend fun deleteItemImage(itemId: Long, imageId: Long): Result<Unit> = error("Unused")
        override suspend fun getItemsFeed(page: Int, size: Int, type: ItemType?, categoryId: Long?, city: String?, query: String?): Result<PagedItems> = error("Unused")
        override suspend fun getItemsSummary(): Result<ItemStats> = error("Unused")
        override suspend fun getItemById(id: Long): Result<ItemDetail> = error("Unused")
        override suspend fun updateItem(id: Long, draft: UpdateItemDraft): Result<ItemDetail> = error("Unused")
        override suspend fun updateItemStatus(id: Long, status: ItemStatus): Result<ItemDetail> = error("Unused")
        override suspend fun deleteItem(id: Long): Result<Unit> = error("Unused")
    }

    private class FakeClaimRepository : ClaimRepository {
        var failNextUpload = false
        var createCalls = 0
        var lastCreatedDraft: CreateClaimDraft? = null
        var lastMyStatusFilter: ClaimStatus? = null
        var lastItemStatusFilter: ClaimStatus? = null

        private var detail = ClaimDetail(
            id = 1042L,
            status = ClaimStatus.PENDING,
            item = ClaimItemPreview(101L, "Black leather wallet", ItemType.FOUND, ItemStatus.OPEN, "Colombo 07"),
            claimant = ClaimParty(20L, "Sachintha Prabash"),
            finder = ClaimParty(10L, "Kasun Silva"),
            description = "Dropped near fountain",
            identifyingDetails = "2 cm scratch",
            ownershipProofType = OwnershipProofType.RECEIPT,
            attachments = listOf(ClaimAttachment(1L, "https://cdn.belongi.app/p1.jpg", "image/jpeg", "p1.jpg")),
            isClaimant = true,
            isFinder = false
        )

        private fun summary(id: Long, status: ClaimStatus) = ClaimSummary(
            id = id,
            status = status,
            ownershipProofType = OwnershipProofType.RECEIPT,
            identifyingDetails = "2 cm scratch",
            item = detail.item,
            claimant = detail.claimant
        )

        override suspend fun validateLocalAttachments(localUriStrings: List<String>, maxAllowedCount: Int): Result<Unit> =
            Result.success(Unit)

        override suspend fun createClaim(draft: CreateClaimDraft): Result<ClaimDetail> {
            createCalls++
            lastCreatedDraft = draft
            return Result.success(detail)
        }

        override suspend fun uploadAttachments(claimId: Long, localUriStrings: List<String>): Result<List<ClaimAttachment>> {
            if (failNextUpload) {
                failNextUpload = false
                return Result.failure(ClaimDomainException(ClaimFailure.NETWORK))
            }
            return Result.success(detail.attachments)
        }

        override suspend fun deleteAttachment(claimId: Long, attachmentId: Long): Result<Unit> = Result.success(Unit)

        override suspend fun getMyClaims(page: Int, size: Int, status: ClaimStatus?): Result<MyClaimsPage> {
            lastMyStatusFilter = status
            val paged = if (page == 0) {
                PagedClaims(
                    claims = listOf(summary(1042L, ClaimStatus.APPROVED), summary(1048L, ClaimStatus.PENDING)),
                    page = 0,
                    size = size,
                    totalElements = 3L,
                    totalPages = 2,
                    hasNext = true
                )
            } else {
                PagedClaims(
                    claims = listOf(summary(1048L, ClaimStatus.PENDING), summary(1019L, ClaimStatus.COMPLETED)),
                    page = 1,
                    size = size,
                    totalElements = 3L,
                    totalPages = 2,
                    hasNext = false
                )
            }
            return Result.success(
                MyClaimsPage(
                    pagedClaims = paged,
                    totalCount = 3L,
                    pendingCount = 1L,
                    approvedCount = 1L,
                    completedCount = 1L
                )
            )
        }

        override suspend fun getClaimsForItem(itemId: Long, page: Int, size: Int, status: ClaimStatus?): Result<PagedClaims> {
            lastItemStatusFilter = status
            return Result.success(
                PagedClaims(
                    claims = listOf(summary(1042L, ClaimStatus.PENDING)),
                    page = page,
                    size = size,
                    totalElements = 3L,
                    totalPages = 1,
                    hasNext = false
                )
            )
        }

        override suspend fun getClaimById(claimId: Long): Result<ClaimDetail> = Result.success(detail)

        override suspend fun reviewClaim(claimId: Long, decision: ClaimStatus, reviewNote: String?): Result<ClaimDetail> {
            detail = detail.copy(
                status = decision,
                reviewNote = reviewNote,
                hasActiveHandoverCode = decision == ClaimStatus.APPROVED
            )
            return Result.success(detail)
        }

        override suspend fun generateHandoverCode(claimId: Long): Result<HandoverCode> =
            Result.success(HandoverCode(claimId = claimId, handoverCode = "482915", expiresAt = "2026-12-31T10:00:00Z"))

        override suspend fun verifyHandover(claimId: Long, handoverCode: String): Result<ClaimDetail> {
            if (handoverCode != "482915") {
                return Result.failure(ClaimDomainException(ClaimFailure.OTP_INVALID))
            }
            detail = detail.copy(
                status = ClaimStatus.COMPLETED,
                item = detail.item.copy(status = ItemStatus.RESOLVED)
            )
            return Result.success(detail)
        }

        override suspend fun withdrawClaim(claimId: Long): Result<ClaimDetail> {
            detail = detail.copy(status = ClaimStatus.WITHDRAWN, hasActiveHandoverCode = false)
            return Result.success(detail)
        }
    }
}
