package com.belongi.mobile.feature.claim.presentation.detail

import androidx.annotation.StringRes
import com.belongi.mobile.feature.claim.domain.model.ClaimDetail

data class ClaimDetailUiState(
    val isLoading: Boolean = true,
    val claim: ClaimDetail? = null,
    @param:StringRes val loadErrorRes: Int? = null,
    val reviewNoteInput: String = "",
    val isActionInProgress: Boolean = false,
    val isGeneratingCode: Boolean = false,
    val generatedPlaintextOtp: String? = null,
    val generatedOtpExpiresAt: String? = null,
    val finderOtpInput: String = "",
    val isVerifyingOtp: Boolean = false,
    @param:StringRes val otpErrorRes: Int? = null,
    val isWithdrawDialogVisible: Boolean = false,
    val deletingAttachmentId: Long? = null,
    val hasMutatedState: Boolean = false,
    @param:StringRes val successBannerRes: Int? = null,
    @param:StringRes val errorBannerRes: Int? = null
)
