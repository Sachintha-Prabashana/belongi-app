package com.belongi.mobile.feature.claim.domain.repository

import com.belongi.mobile.feature.claim.domain.model.ClaimAttachment
import com.belongi.mobile.feature.claim.domain.model.ClaimDetail
import com.belongi.mobile.feature.claim.domain.model.ClaimStatus
import com.belongi.mobile.feature.claim.domain.model.CreateClaimDraft
import com.belongi.mobile.feature.claim.domain.model.HandoverCode
import com.belongi.mobile.feature.claim.domain.model.MyClaimsPage
import com.belongi.mobile.feature.claim.domain.model.PagedClaims

interface ClaimRepository {

    suspend fun validateLocalAttachments(
        localUriStrings: List<String>,
        maxAllowedCount: Int = MAX_CLAIM_ATTACHMENTS
    ): Result<Unit>

    suspend fun createClaim(draft: CreateClaimDraft): Result<ClaimDetail>

    suspend fun uploadAttachments(
        claimId: Long,
        localUriStrings: List<String>
    ): Result<List<ClaimAttachment>>

    suspend fun deleteAttachment(
        claimId: Long,
        attachmentId: Long
    ): Result<Unit>

    suspend fun getMyClaims(
        page: Int,
        size: Int,
        status: ClaimStatus? = null
    ): Result<MyClaimsPage>

    suspend fun getClaimsForItem(
        itemId: Long,
        page: Int,
        size: Int,
        status: ClaimStatus? = null
    ): Result<PagedClaims>

    suspend fun getClaimById(claimId: Long): Result<ClaimDetail>

    suspend fun reviewClaim(
        claimId: Long,
        decision: ClaimStatus,
        reviewNote: String? = null
    ): Result<ClaimDetail>

    suspend fun generateHandoverCode(claimId: Long): Result<HandoverCode>

    suspend fun verifyHandover(
        claimId: Long,
        handoverCode: String
    ): Result<ClaimDetail>

    suspend fun withdrawClaim(claimId: Long): Result<ClaimDetail>

    companion object {
        const val MAX_CLAIM_ATTACHMENTS = 4
    }
}
