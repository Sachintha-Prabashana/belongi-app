package com.belongi.mobile.feature.auth.presentation.login

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.belongi.mobile.R
import com.belongi.mobile.feature.auth.domain.model.EmailValidationError
import com.belongi.mobile.feature.auth.domain.model.LoginFailure
import com.belongi.mobile.feature.auth.domain.model.LoginResult
import com.belongi.mobile.feature.auth.domain.model.PasswordValidationError
import com.belongi.mobile.feature.auth.domain.usecase.GetRememberedEmailUseCase
import com.belongi.mobile.feature.auth.domain.usecase.LoginUseCase
import com.belongi.mobile.ui.components.AppBannerVariant
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val getRememberedEmailUseCase: GetRememberedEmailUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _events = Channel<LoginNavigationEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            val savedEmail = getRememberedEmailUseCase()
            if (savedEmail.isNotBlank()) {
                _uiState.update { state ->
                    if (state.email.isEmpty()) {
                        state.copy(email = savedEmail, rememberMe = true)
                    } else {
                        state
                    }
                }
            }
        }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, emailErrorRes = null, banner = null) }
    }

    fun applyPostRegistrationState(prefillEmail: String?, showRegisteredBanner: Boolean) {
        _uiState.update { state ->
            state.copy(
                email = prefillEmail?.takeIf { it.isNotBlank() } ?: state.email,
                emailErrorRes = null,
                passwordErrorRes = null,
                banner = if (showRegisteredBanner) {
                    LoginBannerMessage(
                        messageRes = R.string.login_success_account_created,
                        variant = AppBannerVariant.SUCCESS
                    )
                } else {
                    state.banner
                }
            )
        }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, passwordErrorRes = null, banner = null) }
    }

    fun onRememberMeChanged(checked: Boolean) {
        _uiState.update { it.copy(rememberMe = checked) }
    }

    fun onGoogleSignInClicked() {
        _uiState.update {
            it.copy(
                banner = LoginBannerMessage(
                    messageRes = R.string.login_info_google_coming_soon,
                    variant = AppBannerVariant.INFO
                )
            )
        }
    }

    fun onSignInClicked() {
        val snapshot = _uiState.value
        if (snapshot.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    emailErrorRes = null,
                    passwordErrorRes = null,
                    banner = null
                )
            }

            when (
                val result = loginUseCase(
                    email = snapshot.email,
                    password = snapshot.password,
                    rememberMe = snapshot.rememberMe
                )
            ) {
                is LoginResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, password = "") }
                    _events.send(LoginNavigationEvent.NavigateToHome)
                }

                is LoginResult.ValidationError -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            emailErrorRes = result.emailError?.toStringRes(),
                            passwordErrorRes = result.passwordError?.toStringRes()
                        )
                    }
                }

                is LoginResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            banner = LoginBannerMessage(
                                messageRes = result.reason.toStringRes(),
                                variant = AppBannerVariant.ERROR
                            )
                        )
                    }
                }
            }
        }
    }

    @StringRes
    private fun EmailValidationError.toStringRes(): Int = when (this) {
        EmailValidationError.REQUIRED -> R.string.login_error_email_required
        EmailValidationError.INVALID_FORMAT -> R.string.login_error_email_invalid
    }

    @StringRes
    private fun PasswordValidationError.toStringRes(): Int = when (this) {
        PasswordValidationError.REQUIRED -> R.string.login_error_password_required
        PasswordValidationError.TOO_SHORT -> R.string.login_error_password_too_short
        PasswordValidationError.TOO_LONG -> R.string.login_error_password_too_long
    }

    @StringRes
    private fun LoginFailure.toStringRes(): Int = when (this) {
        LoginFailure.INVALID_CREDENTIALS -> R.string.login_error_invalid_credentials
        LoginFailure.ACCOUNT_INACTIVE -> R.string.login_error_account_inactive
        LoginFailure.NETWORK -> R.string.login_error_network
        LoginFailure.SERVER -> R.string.login_error_server
        LoginFailure.CONFIGURATION -> R.string.login_error_configuration
    }
}
