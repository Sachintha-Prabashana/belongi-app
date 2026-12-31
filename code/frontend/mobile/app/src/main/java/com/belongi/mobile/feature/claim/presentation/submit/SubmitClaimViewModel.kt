package com.belongi.mobile.feature.claim.presentation.submit

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.belongi.mobile.R
import com.belongi.mobile.feature.claim.domain.model.ClaimDomainException
import com.belongi.mobile.feature.claim.domain.model.ClaimFailure
import com.belongi.mobile.feature.claim.domain.model.CreateClaimDraft
import com.belongi.mobile.feature.claim.domain.model.OwnershipProofType
import com.belongi.mobile.feature.claim.domain.repository.ClaimRepository
import com.belongi.mobile.feature.claim.domain.usecase.CreateClaimUseCase
import com.belongi.mobile.feature.claim.domain.usecase.UploadClaimAttachmentsUseCase
import com.belongi.mobile.feature.claim.domain.usecase.ValidateClaimAttachmentsUseCase
import com.belongi.mobile.feature.claim.presentation.toMessageRes
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.domain.usecase.GetMyItemsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class SubmitClaimViewModel @Inject constructor(
    private val createClaimUseCase: CreateClaimUseCase,
    private val uploadClaimAttachmentsUseCase: UploadClaimAttachmentsUseCase,
    private val validateClaimAttachmentsUseCase: ValidateClaimAttachmentsUseCase,
    private val getMyItemsUseCase: GetMyItemsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubmitClaimUiState())
    val uiState: StateFlow<SubmitClaimUiState> = _uiState.asStateFlow()

    private val _events = Channel<SubmitClaimEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun initialize(itemId: Long, itemTitle: String, itemCity: String) {
        if (_uiState.value.targetItemId == itemId) return
        _uiState.update {
            it.copy(
                targetItemId = itemId,
                targetItemTitle = itemTitle,
                targetItemCity = itemCity
            )
        }

        viewModelScope.launch {
            val openLost = getMyItemsUseCase(
                page = 0,
                size = 20,
                type = ItemType.LOST,
                status = ItemStatus.OPEN
            ).getOrNull()?.pagedItems?.items.orEmpty()

            _uiState.update { it.copy(linkableLostReports = openLost) }
        }
    }

    fun onProofTypeSelected(type: OwnershipProofType) {
        if (_uiState.value.createdClaimId != null) return
        _uiState.update { it.copy(selectedProofType = type) }
    }

    fun onIdentifyingDetailsChanged(value: String) {
        if (_uiState.value.createdClaimId != null) return
        _uiState.update {
            it.copy(
                identifyingDetails = value,
                identifyingDetailsErrorRes = null
            )
        }
    }

    fun onDescriptionChanged(value: String) {
        if (_uiState.value.createdClaimId != null) return
        _uiState.update {
            it.copy(
                description = value,
                descriptionErrorRes = null
            )
        }
    }

    fun onLostLocationChanged(value: String) {
        if (_uiState.value.createdClaimId != null) return
        _uiState.update {
            it.copy(
                lostLocation = value,
                lostLocationErrorRes = null
            )
        }
    }

    fun onOpenDatePicker() {
        if (_uiState.value.createdClaimId != null) return
        _uiState.update { it.copy(isDatePickerOpen = true) }
    }

    fun onDismissDatePicker() {
        _uiState.update { it.copy(isDatePickerOpen = false) }
    }

    fun onLostDateSelected(date: LocalDate?) {
        _uiState.update {
            it.copy(
                lostDate = date,
                isDatePickerOpen = false,
                lostDateErrorRes = null
            )
        }
    }

    fun onLinkedLostReportSelected(lostItemId: Long?) {
        if (_uiState.value.createdClaimId != null) return
        _uiState.update { it.copy(selectedLostItemId = lostItemId) }
    }

    fun onPhotosPicked(uris: List<String>) {
        if (uris.isEmpty()) return
        _uiState.update { current ->
            val combined = (current.selectedLocalPhotoUris + uris)
                .distinct()
                .take(MAX_PHOTOS)
            current.copy(
                selectedLocalPhotoUris = combined,
                errorBannerRes = null
            )
        }
    }

    fun onRemoveLocalPhoto(uri: String) {
        _uiState.update { current ->
            current.copy(
                selectedLocalPhotoUris = current.selectedLocalPhotoUris.filterNot { it == uri },
                errorBannerRes = null
            )
        }
    }

    fun onPhotoError(@StringRes errorRes: Int) {
        _uiState.update { it.copy(errorBannerRes = errorRes) }
    }

    fun onOpenWithoutPhotosClicked() {
        val claimId = _uiState.value.createdClaimId ?: return
        viewModelScope.launch {
            _events.send(SubmitClaimEvent.ClaimSubmitted(claimId))
        }
    }

    fun onSubmitClicked() {
        val state = _uiState.value
        if (state.isSubmitting) return

        // Duplicate-safe Step 2 retry if claim was already created
        val existingClaimId = state.createdClaimId
        if (existingClaimId != null) {
            if (state.selectedLocalPhotoUris.isEmpty()) {
                viewModelScope.launch {
                    _events.send(SubmitClaimEvent.ClaimSubmitted(existingClaimId))
                }
            } else {
                uploadAttachmentsForCreatedClaim(existingClaimId, state.selectedLocalPhotoUris)
            }
            return
        }

        val trimmedIdentifying = state.identifyingDetails.trim()
        val trimmedDescription = state.description.trim()
        val trimmedLocation = state.lostLocation.trim()

        val identifyingError = when {
            trimmedIdentifying.length < MIN_PROOF_LENGTH -> R.string.claim_error_identifying_required
            trimmedIdentifying.length > MAX_TEXT_LENGTH -> R.string.claim_error_identifying_too_long
            else -> null
        }
        val descriptionError = when {
            trimmedDescription.length < MIN_PROOF_LENGTH -> R.string.claim_error_description_required
            trimmedDescription.length > MAX_TEXT_LENGTH -> R.string.claim_error_description_too_long
            else -> null
        }
        val locationError = if (trimmedLocation.length > MAX_LOCATION_LENGTH) {
            R.string.claim_error_location_too_long
        } else {
            null
        }
        val dateError = if (state.lostDate != null && state.lostDate.isAfter(LocalDate.now())) {
            R.string.claim_error_date_future
        } else {
            null
        }

        if (identifyingError != null || descriptionError != null || locationError != null || dateError != null) {
            _uiState.update {
                it.copy(
                    identifyingDetailsErrorRes = identifyingError,
                    descriptionErrorRes = descriptionError,
                    lostLocationErrorRes = locationError,
                    lostDateErrorRes = dateError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    errorBannerRes = null,
                    isPartialUploadFailure = false
                )
            }

            if (state.selectedLocalPhotoUris.isNotEmpty()) {
                validateClaimAttachmentsUseCase(state.selectedLocalPhotoUris).onFailure { err ->
                    val failure = (err as? ClaimDomainException)?.failure ?: ClaimFailure.PHOTO_READ_FAILED
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorBannerRes = failure.toMessageRes()
                        )
                    }
                    return@launch
                }
            }

            createClaimUseCase(
                CreateClaimDraft(
                    itemId = state.targetItemId,
                    lostItemId = state.selectedLostItemId,
                    description = trimmedDescription,
                    lostLocation = trimmedLocation.takeIf { it.isNotEmpty() },
                    lostDate = state.lostDate,
                    identifyingDetails = trimmedIdentifying,
                    ownershipProofType = state.selectedProofType
                )
            ).fold(
                onSuccess = { created ->
                    _uiState.update { it.copy(createdClaimId = created.id) }
                    if (state.selectedLocalPhotoUris.isEmpty()) {
                        _uiState.update { it.copy(isSubmitting = false) }
                        _events.send(SubmitClaimEvent.ClaimSubmitted(created.id))
                    } else {
                        uploadAttachmentsForCreatedClaim(created.id, state.selectedLocalPhotoUris)
                    }
                },
                onFailure = { err ->
                    val failure = (err as? ClaimDomainException)?.failure ?: ClaimFailure.SERVER
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorBannerRes = failure.toMessageRes()
                        )
                    }
                }
            )
        }
    }

    private fun uploadAttachmentsForCreatedClaim(claimId: Long, uris: List<String>) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    isPartialUploadFailure = false,
                    errorBannerRes = null
                )
            }

            uploadClaimAttachmentsUseCase(claimId, uris).fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    _events.send(SubmitClaimEvent.ClaimSubmitted(claimId))
                },
                onFailure = { _ ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isPartialUploadFailure = true,
                            errorBannerRes = R.string.claim_error_partial_photo_upload
                        )
                    }
                }
            )
        }
    }

    companion object {
        const val MAX_PHOTOS = ClaimRepository.MAX_CLAIM_ATTACHMENTS
        const val MIN_PROOF_LENGTH = 8
        const val MAX_TEXT_LENGTH = 2000
        const val MAX_LOCATION_LENGTH = 200
    }
}
