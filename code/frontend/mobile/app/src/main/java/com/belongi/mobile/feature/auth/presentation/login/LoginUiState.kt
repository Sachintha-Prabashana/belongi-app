package com.belongi.mobile.feature.auth.presentation.login

import androidx.annotation.StringRes
import com.belongi.mobile.ui.components.AppBannerVariant

data class LoginBannerMessage(
    @param:StringRes val messageRes: Int,
    val variant: AppBannerVariant = AppBannerVariant.ERROR
)

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val rememberMe: Boolean = false,
    @param:StringRes val emailErrorRes: Int? = null,
    @param:StringRes val passwordErrorRes: Int? = null,
    val banner: LoginBannerMessage? = null,
    val isLoading: Boolean = false
)

sealed interface LoginNavigationEvent {
    data object NavigateToHome : LoginNavigationEvent
}
