package com.belongi.mobile.feature.claim.domain.usecase

import com.belongi.mobile.feature.claim.domain.model.ClaimAttachment
import com.belongi.mobile.feature.claim.domain.model.ClaimDetail
import com.belongi.mobile.feature.claim.domain.model.ClaimStatus
import com.belongi.mobile.feature.claim.domain.model.CreateClaimDraft
import com.belongi.mobile.feature.claim.domain.model.HandoverCode
import com.belongi.mobile.feature.claim.domain.model.MyClaimsPage
import com.belongi.mobile.feature.claim.domain.model.PagedClaims
import com.belongi.mobile.feature.claim.domain.repository.ClaimRepository
import javax.inject.Inject

class ValidateClaimAttachmentsUseCase @Inject constructor(
    private val repository: ClaimRepository
) {
    suspend operator fun invoke(
        localUriStrings: List<String>,
        maxAllowedCount: Int = ClaimRepository.MAX_CLAIM_ATTACHMENTS
    ): Result<Unit> = repository.validateLocalAttachments(localUriStrings, maxAllowedCount)
}

class CreateClaimUseCase @Inject constructor(
    private val repository: ClaimRepository
) {
    suspend operator fun invoke(draft: CreateClaimDraft): Result<ClaimDetail> =
        repository.createClaim(draft)
}

class UploadClaimAttachmentsUseCase @Inject constructor(
    private val repository: ClaimRepository
) {
    suspend operator fun invoke(
        claimId: Long,
        localUriStrings: List<String>
    ): Result<List<ClaimAttachment>> = repository.uploadAttachments(claimId, localUriStrings)
}

class DeleteClaimAttachmentUseCase @Inject constructor(
    private val repository: ClaimRepository
) {
    suspend operator fun invoke(
        claimId: Long,
        attachmentId: Long
    ): Result<Unit> = repository.deleteAttachment(claimId, attachmentId)
}

class GetMyClaimsUseCase @Inject constructor(
    private val repository: ClaimRepository
) {
    suspend operator fun invoke(
        page: Int,
        size: Int = DEFAULT_PAGE_SIZE,
        status: ClaimStatus? = null
    ): Result<MyClaimsPage> = repository.getMyClaims(page = page, size = size, status = status)

    companion object {
        const val DEFAULT_PAGE_SIZE = 10
    }
}

class GetItemClaimsUseCase @Inject constructor(
    private val repository: ClaimRepository
) {
    suspend operator fun invoke(
        itemId: Long,
        page: Int,
        size: Int = DEFAULT_PAGE_SIZE,
        status: ClaimStatus? = null
    ): Result<PagedClaims> = repository.getClaimsForItem(
        itemId = itemId,
        page = page,
        size = size,
        status = status
    )

    companion object {
        const val DEFAULT_PAGE_SIZE = 10
    }
}

class GetClaimDetailUseCase @Inject constructor(
    private val repository: ClaimRepository
) {
    suspend operator fun invoke(claimId: Long): Result<ClaimDetail> =
        repository.getClaimById(claimId)
}

class ReviewClaimUseCase @Inject constructor(
    private val repository: ClaimRepository
) {
    suspend operator fun invoke(
        claimId: Long,
        decision: ClaimStatus,
        reviewNote: String? = null
    ): Result<ClaimDetail> = repository.reviewClaim(
        claimId = claimId,
        decision = decision,
        reviewNote = reviewNote
    )
}

class GenerateHandoverCodeUseCase @Inject constructor(
    private val repository: ClaimRepository
) {
    suspend operator fun invoke(claimId: Long): Result<HandoverCode> =
        repository.generateHandoverCode(claimId)
}

class VerifyHandoverUseCase @Inject constructor(
    private val repository: ClaimRepository
) {
    suspend operator fun invoke(
        claimId: Long,
        handoverCode: String
    ): Result<ClaimDetail> = repository.verifyHandover(claimId, handoverCode)
}

class WithdrawClaimUseCase @Inject constructor(
    private val repository: ClaimRepository
) {
    suspend operator fun invoke(claimId: Long): Result<ClaimDetail> =
        repository.withdrawClaim(claimId)
}
