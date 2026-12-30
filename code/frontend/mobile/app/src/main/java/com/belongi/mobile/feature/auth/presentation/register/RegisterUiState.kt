package com.belongi.mobile.feature.auth.presentation.register

import androidx.annotation.StringRes
import com.belongi.mobile.ui.components.AppBannerVariant

data class RegisterBannerMessage(
    @param:StringRes val messageRes: Int,
    val variant: AppBannerVariant = AppBannerVariant.ERROR
)

data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val phoneNumber: String = "",
    val acceptedTerms: Boolean = false,
    @param:StringRes val fullNameErrorRes: Int? = null,
    @param:StringRes val emailErrorRes: Int? = null,
    @param:StringRes val passwordErrorRes: Int? = null,
    @param:StringRes val confirmPasswordErrorRes: Int? = null,
    @param:StringRes val phoneNumberErrorRes: Int? = null,
    @param:StringRes val termsErrorRes: Int? = null,
    val banner: RegisterBannerMessage? = null,
    val isLoading: Boolean = false
)

sealed interface RegisterNavigationEvent {
    data class NavigateToLogin(val registeredEmail: String) : RegisterNavigationEvent
}
