package com.belongi.mobile.feature.claim.presentation.submit

import androidx.annotation.StringRes
import com.belongi.mobile.feature.claim.domain.model.OwnershipProofType
import com.belongi.mobile.feature.item.domain.model.ItemSummary
import java.time.LocalDate

data class SubmitClaimUiState(
    val targetItemId: Long = 0L,
    val targetItemTitle: String = "",
    val targetItemCity: String = "",
    val selectedProofType: OwnershipProofType = OwnershipProofType.RECEIPT,
    val identifyingDetails: String = "",
    val description: String = "",
    val lostLocation: String = "",
    val lostDate: LocalDate? = null,
    val isDatePickerOpen: Boolean = false,
    val linkableLostReports: List<ItemSummary> = emptyList(),
    val selectedLostItemId: Long? = null,
    val selectedLocalPhotoUris: List<String> = emptyList(),
    val isSubmitting: Boolean = false,
    val createdClaimId: Long? = null,
    val isPartialUploadFailure: Boolean = false,
    @param:StringRes val identifyingDetailsErrorRes: Int? = null,
    @param:StringRes val descriptionErrorRes: Int? = null,
    @param:StringRes val lostLocationErrorRes: Int? = null,
    @param:StringRes val lostDateErrorRes: Int? = null,
    @param:StringRes val errorBannerRes: Int? = null
)

sealed interface SubmitClaimEvent {
    data class ClaimSubmitted(val claimId: Long) : SubmitClaimEvent
}
