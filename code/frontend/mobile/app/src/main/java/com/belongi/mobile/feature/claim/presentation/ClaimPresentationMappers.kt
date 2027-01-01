package com.belongi.mobile.feature.claim.presentation

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.belongi.mobile.R
import com.belongi.mobile.feature.claim.domain.model.ClaimFailure
import com.belongi.mobile.feature.claim.domain.model.ClaimStatus
import com.belongi.mobile.feature.claim.domain.model.OwnershipProofType
import com.belongi.mobile.feature.item.presentation.PillVisualStyle

@Composable
fun ClaimStatus.toPillStyle(): PillVisualStyle {
    val cs = MaterialTheme.colorScheme
    return when (this) {
        ClaimStatus.PENDING -> PillVisualStyle(
            label = stringResource(R.string.claim_badge_pending),
            containerColor = cs.tertiaryContainer,
            contentColor = cs.onTertiaryContainer
        )
        ClaimStatus.APPROVED -> PillVisualStyle(
            label = stringResource(R.string.claim_badge_approved),
            containerColor = cs.secondaryContainer,
            contentColor = cs.onSecondaryContainer
        )
        ClaimStatus.COMPLETED -> PillVisualStyle(
            label = stringResource(R.string.claim_badge_completed),
            containerColor = cs.primaryContainer,
            contentColor = cs.onPrimaryContainer
        )
        ClaimStatus.REJECTED -> PillVisualStyle(
            label = stringResource(R.string.claim_badge_rejected),
            containerColor = cs.errorContainer,
            contentColor = cs.onErrorContainer
        )
        ClaimStatus.WITHDRAWN -> PillVisualStyle(
            label = stringResource(R.string.claim_badge_withdrawn),
            containerColor = cs.surfaceVariant,
            contentColor = cs.onSurfaceVariant
        )
    }
}

@StringRes
fun OwnershipProofType.labelRes(): Int = when (this) {
    OwnershipProofType.RECEIPT -> R.string.claim_proof_receipt
    OwnershipProofType.ORIGINAL_PHOTO -> R.string.claim_proof_original_photo
    OwnershipProofType.OWNERSHIP_DOCUMENT -> R.string.claim_proof_document
    OwnershipProofType.OTHER -> R.string.claim_proof_other
}

@StringRes
fun ClaimFailure.toMessageRes(): Int = when (this) {
    ClaimFailure.CONFIGURATION -> R.string.login_error_configuration
    ClaimFailure.NETWORK -> R.string.login_error_network
    ClaimFailure.UNAUTHORIZED -> R.string.admin_category_error_unauthorized
    ClaimFailure.FORBIDDEN -> R.string.claim_error_forbidden
    ClaimFailure.NOT_FOUND -> R.string.claim_error_not_found
    ClaimFailure.ITEM_NOT_CLAIMABLE -> R.string.claim_error_item_not_claimable
    ClaimFailure.OWN_ITEM_NOT_ALLOWED -> R.string.claim_error_own_item
    ClaimFailure.DUPLICATE_ACTIVE_CLAIM -> R.string.claim_error_duplicate_active
    ClaimFailure.ANOTHER_CLAIM_ALREADY_APPROVED -> R.string.claim_error_another_approved
    ClaimFailure.OTP_INVALID -> R.string.claim_error_otp_invalid
    ClaimFailure.OTP_EXPIRED -> R.string.claim_error_otp_expired
    ClaimFailure.PHOTO_MAX_COUNT_EXCEEDED -> R.string.item_error_photo_max_count
    ClaimFailure.PHOTO_INVALID_FORMAT -> R.string.item_error_photo_invalid_format
    ClaimFailure.PHOTO_TOO_LARGE -> R.string.item_error_photo_too_large
    ClaimFailure.PHOTO_READ_FAILED -> R.string.item_error_photo_read_failed
    ClaimFailure.MEDIA_STORAGE -> R.string.item_error_media_storage
    ClaimFailure.INVALID_INPUT -> R.string.register_error_invalid_input
    ClaimFailure.SERVER -> R.string.login_error_server
}
