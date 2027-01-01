package com.belongi.mobile.feature.claim.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.belongi.mobile.R
import com.belongi.mobile.feature.claim.domain.model.ClaimDomainException
import com.belongi.mobile.feature.claim.domain.model.ClaimFailure
import com.belongi.mobile.feature.claim.domain.model.ClaimStatus
import com.belongi.mobile.feature.claim.domain.usecase.DeleteClaimAttachmentUseCase
import com.belongi.mobile.feature.claim.domain.usecase.GenerateHandoverCodeUseCase
import com.belongi.mobile.feature.claim.domain.usecase.GetClaimDetailUseCase
import com.belongi.mobile.feature.claim.domain.usecase.ReviewClaimUseCase
import com.belongi.mobile.feature.claim.domain.usecase.VerifyHandoverUseCase
import com.belongi.mobile.feature.claim.domain.usecase.WithdrawClaimUseCase
import com.belongi.mobile.feature.claim.presentation.toMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClaimDetailViewModel @Inject constructor(
    private val getClaimDetailUseCase: GetClaimDetailUseCase,
    private val reviewClaimUseCase: ReviewClaimUseCase,
    private val generateHandoverCodeUseCase: GenerateHandoverCodeUseCase,
    private val verifyHandoverUseCase: VerifyHandoverUseCase,
    private val withdrawClaimUseCase: WithdrawClaimUseCase,
    private val deleteClaimAttachmentUseCase: DeleteClaimAttachmentUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClaimDetailUiState())
    val uiState: StateFlow<ClaimDetailUiState> = _uiState.asStateFlow()

    fun loadClaim(claimId: Long, forceRefresh: Boolean = false) {
        if (!forceRefresh && _uiState.value.claim?.id == claimId) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = it.claim == null,
                    loadErrorRes = null,
                    errorBannerRes = null
                )
            }

            getClaimDetailUseCase(claimId).fold(
                onSuccess = { detail ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            claim = detail,
                            loadErrorRes = null
                        )
                    }
                },
                onFailure = { err ->
                    val failure = (err as? ClaimDomainException)?.failure ?: ClaimFailure.SERVER
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadErrorRes = if (it.claim == null) failure.toMessageRes() else null,
                            errorBannerRes = if (it.claim != null) failure.toMessageRes() else null
                        )
                    }
                }
            )
        }
    }

    fun onReviewNoteChanged(value: String) {
        _uiState.update { it.copy(reviewNoteInput = value) }
    }

    fun onSubmitReview(decision: ClaimStatus) {
        val current = _uiState.value.claim ?: return
        if (_uiState.value.isActionInProgress || _uiState.value.isVerifyingOtp) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isActionInProgress = true,
                    errorBannerRes = null,
                    successBannerRes = null
                )
            }

            reviewClaimUseCase(
                claimId = current.id,
                decision = decision,
                reviewNote = _uiState.value.reviewNoteInput
            ).fold(
                onSuccess = { updated ->
                    _uiState.update {
                        it.copy(
                            isActionInProgress = false,
                            claim = updated,
                            hasMutatedState = true,
                            successBannerRes = if (decision == ClaimStatus.APPROVED) {
                                R.string.claim_approved_banner
                            } else {
                                R.string.claim_rejected_banner
                            }
                        )
                    }
                },
                onFailure = { err ->
                    val failure = (err as? ClaimDomainException)?.failure ?: ClaimFailure.SERVER
                    _uiState.update {
                        it.copy(
                            isActionInProgress = false,
                            errorBannerRes = failure.toMessageRes()
                        )
                    }
                }
            )
        }
    }

    fun onGenerateHandoverCodeClicked() {
        val current = _uiState.value.claim ?: return
        if (_uiState.value.isGeneratingCode) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isGeneratingCode = true,
                    errorBannerRes = null,
                    successBannerRes = null
                )
            }

            generateHandoverCodeUseCase(current.id).fold(
                onSuccess = { generated ->
                    _uiState.update {
                        it.copy(
                            isGeneratingCode = false,
                            generatedPlaintextOtp = generated.handoverCode,
                            generatedOtpExpiresAt = generated.expiresAt,
                            claim = it.claim?.copy(
                                hasActiveHandoverCode = true,
                                handoverCodeExpiresAt = generated.expiresAt
                            )
                        )
                    }
                },
                onFailure = { err ->
                    val failure = (err as? ClaimDomainException)?.failure ?: ClaimFailure.SERVER
                    _uiState.update {
                        it.copy(
                            isGeneratingCode = false,
                            errorBannerRes = failure.toMessageRes()
                        )
                    }
                }
            )
        }
    }

    fun onOtpInputChanged(value: String) {
        _uiState.update {
            it.copy(
                finderOtpInput = value,
                otpErrorRes = null
            )
        }
    }

    fun onConfirmHandoverClicked() {
        val current = _uiState.value.claim ?: return
        val code = _uiState.value.finderOtpInput.trim()
        if (code.length != 6 || !code.all { it.isDigit() }) {
            _uiState.update { it.copy(otpErrorRes = R.string.claim_error_otp_invalid_length) }
            return
        }
        if (_uiState.value.isVerifyingOtp || _uiState.value.isActionInProgress) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isVerifyingOtp = true,
                    otpErrorRes = null,
                    errorBannerRes = null,
                    successBannerRes = null
                )
            }

            verifyHandoverUseCase(
                claimId = current.id,
                handoverCode = code
            ).fold(
                onSuccess = { completed ->
                    _uiState.update {
                        it.copy(
                            isVerifyingOtp = false,
                            claim = completed,
                            finderOtpInput = "",
                            hasMutatedState = true,
                            successBannerRes = R.string.claim_completed_banner
                        )
                    }
                },
                onFailure = { err ->
                    val failure = (err as? ClaimDomainException)?.failure ?: ClaimFailure.SERVER
                    val inlineError = when (failure) {
                        ClaimFailure.OTP_INVALID, ClaimFailure.OTP_EXPIRED -> failure.toMessageRes()
                        else -> null
                    }
                    _uiState.update {
                        it.copy(
                            isVerifyingOtp = false,
                            otpErrorRes = inlineError,
                            errorBannerRes = if (inlineError == null) failure.toMessageRes() else null
                        )
                    }
                }
            )
        }
    }

    fun onRequestWithdraw() {
        _uiState.update { it.copy(isWithdrawDialogVisible = true) }
    }

    fun onDismissWithdrawDialog() {
        if (_uiState.value.isActionInProgress) return
        _uiState.update { it.copy(isWithdrawDialogVisible = false) }
    }

    fun onConfirmWithdraw() {
        val current = _uiState.value.claim ?: return
        if (_uiState.value.isActionInProgress) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isActionInProgress = true,
                    isWithdrawDialogVisible = false,
                    errorBannerRes = null,
                    successBannerRes = null
                )
            }

            withdrawClaimUseCase(current.id).fold(
                onSuccess = { updated ->
                    _uiState.update {
                        it.copy(
                            isActionInProgress = false,
                            claim = updated,
                            generatedPlaintextOtp = null,
                            generatedOtpExpiresAt = null,
                            hasMutatedState = true,
                            successBannerRes = R.string.claim_withdrawn_banner
                        )
                    }
                },
                onFailure = { err ->
                    val failure = (err as? ClaimDomainException)?.failure ?: ClaimFailure.SERVER
                    _uiState.update {
                        it.copy(
                            isActionInProgress = false,
                            errorBannerRes = failure.toMessageRes()
                        )
                    }
                }
            )
        }
    }

    fun onDeleteAttachmentClicked(attachmentId: Long) {
        val current = _uiState.value.claim ?: return
        if (_uiState.value.deletingAttachmentId != null) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    deletingAttachmentId = attachmentId,
                    errorBannerRes = null
                )
            }

            deleteClaimAttachmentUseCase(current.id, attachmentId).fold(
                onSuccess = {
                    _uiState.update { state ->
                        val updatedAttachments = state.claim?.attachments
                            ?.filterNot { it.id == attachmentId }
                            .orEmpty()
                        state.copy(
                            deletingAttachmentId = null,
                            hasMutatedState = true,
                            claim = state.claim?.copy(attachments = updatedAttachments)
                        )
                    }
                },
                onFailure = { err ->
                    val failure = (err as? ClaimDomainException)?.failure ?: ClaimFailure.SERVER
                    _uiState.update {
                        it.copy(
                            deletingAttachmentId = null,
                            errorBannerRes = failure.toMessageRes()
                        )
                    }
                }
            )
        }
    }
}
