package com.belongi.mobile.feature.claim.data.remote.dto

import com.belongi.mobile.core.network.PagedResponseDto
import com.belongi.mobile.feature.claim.domain.model.ClaimAttachment
import com.belongi.mobile.feature.claim.domain.model.ClaimDetail
import com.belongi.mobile.feature.claim.domain.model.ClaimItemPreview
import com.belongi.mobile.feature.claim.domain.model.ClaimParty
import com.belongi.mobile.feature.claim.domain.model.ClaimStatus
import com.belongi.mobile.feature.claim.domain.model.ClaimSummary
import com.belongi.mobile.feature.claim.domain.model.HandoverCode
import com.belongi.mobile.feature.claim.domain.model.MyClaimsPage
import com.belongi.mobile.feature.claim.domain.model.OwnershipProofType
import com.belongi.mobile.feature.claim.domain.model.PagedClaims
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemType
import kotlinx.serialization.Serializable

@Serializable
data class ClaimPartyResponseDto(
    val id: Long,
    val fullName: String = "",
    val profileImageUrl: String? = null
) {
    fun toDomain(): ClaimParty = ClaimParty(
        id = id,
        fullName = fullName,
        profileImageUrl = profileImageUrl
    )
}

@Serializable
data class ClaimItemPreviewDto(
    val id: Long,
    val title: String = "",
    val itemType: String = "FOUND",
    val status: String = "OPEN",
    val city: String = "",
    val thumbnailUrl: String? = null
) {
    fun toDomain(): ClaimItemPreview = ClaimItemPreview(
        id = id,
        title = title,
        itemType = ItemType.fromWire(itemType),
        status = ItemStatus.fromWire(status),
        city = city,
        thumbnailUrl = thumbnailUrl
    )
}

@Serializable
data class ClaimAttachmentResponseDto(
    val id: Long,
    val fileUrl: String,
    val fileType: String = "image/jpeg",
    val fileName: String? = null,
    val createdAt: String? = null
) {
    fun toDomain(): ClaimAttachment = ClaimAttachment(
        id = id,
        fileUrl = fileUrl,
        fileType = fileType,
        fileName = fileName,
        createdAt = createdAt
    )
}

@Serializable
data class ClaimSummaryResponseDto(
    val id: Long,
    val status: String,
    val ownershipProofType: String? = null,
    val description: String? = null,
    val identifyingDetails: String? = null,
    val reviewNote: String? = null,
    val item: ClaimItemPreviewDto,
    val lostItemId: Long? = null,
    val claimant: ClaimPartyResponseDto,
    val attachmentCount: Int = 0,
    val handoverCodeExpiresAt: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
) {
    fun toDomain(): ClaimSummary = ClaimSummary(
        id = id,
        status = ClaimStatus.fromWire(status),
        ownershipProofType = OwnershipProofType.fromWire(ownershipProofType),
        description = description.orEmpty(),
        identifyingDetails = identifyingDetails.orEmpty(),
        reviewNote = reviewNote,
        item = item.toDomain(),
        lostItemId = lostItemId,
        claimant = claimant.toDomain(),
        attachmentCount = attachmentCount,
        handoverCodeExpiresAt = handoverCodeExpiresAt,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Serializable
data class ClaimDetailResponseDto(
    val id: Long,
    val status: String,
    val item: ClaimItemPreviewDto,
    val lostItem: ClaimItemPreviewDto? = null,
    val claimant: ClaimPartyResponseDto,
    val finder: ClaimPartyResponseDto,
    val description: String = "",
    val lostLocation: String? = null,
    val lostDate: String? = null,
    val identifyingDetails: String = "",
    val ownershipProofType: String? = null,
    val attachments: List<ClaimAttachmentResponseDto> = emptyList(),
    val reviewedBy: ClaimPartyResponseDto? = null,
    val reviewedAt: String? = null,
    val reviewNote: String? = null,
    val hasActiveHandoverCode: Boolean = false,
    val handoverCodeExpiresAt: String? = null,
    val handoverConfirmedAt: String? = null,
    val isClaimant: Boolean? = null,
    val isFinder: Boolean? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
) {
    fun toDomain(): ClaimDetail = ClaimDetail(
        id = id,
        status = ClaimStatus.fromWire(status),
        item = item.toDomain(),
        lostItem = lostItem?.toDomain(),
        claimant = claimant.toDomain(),
        finder = finder.toDomain(),
        description = description,
        lostLocation = lostLocation,
        lostDate = lostDate,
        identifyingDetails = identifyingDetails,
        ownershipProofType = OwnershipProofType.fromWire(ownershipProofType),
        attachments = attachments.map { it.toDomain() },
        reviewedBy = reviewedBy?.toDomain(),
        reviewedAt = reviewedAt,
        reviewNote = reviewNote,
        hasActiveHandoverCode = hasActiveHandoverCode,
        handoverCodeExpiresAt = handoverCodeExpiresAt,
        handoverConfirmedAt = handoverConfirmedAt,
        isClaimant = isClaimant ?: false,
        isFinder = isFinder ?: false,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Serializable
data class HandoverCodeResponseDto(
    val claimId: Long,
    val handoverCode: String,
    val expiresAt: String
) {
    fun toDomain(): HandoverCode = HandoverCode(
        claimId = claimId,
        handoverCode = handoverCode,
        expiresAt = expiresAt
    )
}

@Serializable
data class MyClaimsPageResponseDto(
    val page: PagedResponseDto<ClaimSummaryResponseDto>,
    val totalCount: Long = 0L,
    val pendingCount: Long = 0L,
    val approvedCount: Long = 0L,
    val completedCount: Long = 0L
) {
    fun toDomain(): MyClaimsPage = MyClaimsPage(
        pagedClaims = page.toDomainClaimsPage(),
        totalCount = totalCount,
        pendingCount = pendingCount,
        approvedCount = approvedCount,
        completedCount = completedCount
    )
}

fun PagedResponseDto<ClaimSummaryResponseDto>.toDomainClaimsPage(): PagedClaims = PagedClaims(
    claims = content.map { it.toDomain() },
    page = page,
    size = size,
    totalElements = totalElements,
    totalPages = totalPages,
    hasNext = hasNext
)
