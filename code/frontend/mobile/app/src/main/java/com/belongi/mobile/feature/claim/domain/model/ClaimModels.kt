package com.belongi.mobile.feature.claim.domain.model

import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemType
import java.time.LocalDate

enum class ClaimStatus {
    PENDING,
    APPROVED,
    REJECTED,
    WITHDRAWN,
    COMPLETED;

    val isActive: Boolean
        get() = this == PENDING || this == APPROVED

    companion object {
        fun fromWire(raw: String?): ClaimStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: PENDING
    }
}

enum class OwnershipProofType {
    RECEIPT,
    ORIGINAL_PHOTO,
    OWNERSHIP_DOCUMENT,
    OTHER;

    companion object {
        fun fromWire(raw: String?): OwnershipProofType? =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) }
    }
}

data class ClaimParty(
    val id: Long,
    val fullName: String,
    val profileImageUrl: String? = null
) {
    val initials: String
        get() = fullName.trim()
            .split("\\s+".toRegex())
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "B" }
}

data class ClaimItemPreview(
    val id: Long,
    val title: String,
    val itemType: ItemType,
    val status: ItemStatus,
    val city: String,
    val thumbnailUrl: String? = null
)

data class ClaimAttachment(
    val id: Long,
    val fileUrl: String,
    val fileType: String,
    val fileName: String? = null,
    val createdAt: String? = null
)

data class ClaimSummary(
    val id: Long,
    val status: ClaimStatus,
    val ownershipProofType: OwnershipProofType? = null,
    val description: String = "",
    val identifyingDetails: String = "",
    val reviewNote: String? = null,
    val item: ClaimItemPreview,
    val lostItemId: Long? = null,
    val claimant: ClaimParty,
    val attachmentCount: Int = 0,
    val handoverCodeExpiresAt: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class ClaimDetail(
    val id: Long,
    val status: ClaimStatus,
    val item: ClaimItemPreview,
    val lostItem: ClaimItemPreview? = null,
    val claimant: ClaimParty,
    val finder: ClaimParty,
    val description: String,
    val lostLocation: String? = null,
    val lostDate: String? = null,
    val identifyingDetails: String,
    val ownershipProofType: OwnershipProofType? = null,
    val attachments: List<ClaimAttachment> = emptyList(),
    val reviewedBy: ClaimParty? = null,
    val reviewedAt: String? = null,
    val reviewNote: String? = null,
    val hasActiveHandoverCode: Boolean = false,
    val handoverCodeExpiresAt: String? = null,
    val handoverConfirmedAt: String? = null,
    val isClaimant: Boolean = false,
    val isFinder: Boolean = false,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class HandoverCode(
    val claimId: Long,
    val handoverCode: String,
    val expiresAt: String
)

data class PagedClaims(
    val claims: List<ClaimSummary>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
    val hasNext: Boolean
)

data class MyClaimsPage(
    val pagedClaims: PagedClaims,
    val totalCount: Long,
    val pendingCount: Long,
    val approvedCount: Long,
    val completedCount: Long
)

data class CreateClaimDraft(
    val itemId: Long,
    val lostItemId: Long? = null,
    val description: String,
    val lostLocation: String? = null,
    val lostDate: LocalDate? = null,
    val identifyingDetails: String,
    val ownershipProofType: OwnershipProofType
)

enum class ClaimFailure {
    INVALID_INPUT,
    ITEM_NOT_CLAIMABLE,
    OWN_ITEM_NOT_ALLOWED,
    DUPLICATE_ACTIVE_CLAIM,
    ANOTHER_CLAIM_ALREADY_APPROVED,
    OTP_INVALID,
    OTP_EXPIRED,
    PHOTO_MAX_COUNT_EXCEEDED,
    PHOTO_INVALID_FORMAT,
    PHOTO_TOO_LARGE,
    PHOTO_READ_FAILED,
    MEDIA_STORAGE,
    UNAUTHORIZED,
    FORBIDDEN,
    NOT_FOUND,
    NETWORK,
    CONFIGURATION,
    SERVER
}

class ClaimDomainException(
    val failure: ClaimFailure
) : Exception(failure.name)
