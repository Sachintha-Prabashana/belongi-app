package com.belongi.mobile.feature.auth.presentation.register

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.belongi.mobile.R
import com.belongi.mobile.feature.auth.domain.model.ConfirmPasswordValidationError
import com.belongi.mobile.feature.auth.domain.model.FullNameValidationError
import com.belongi.mobile.feature.auth.domain.model.PhoneNumberValidationError
import com.belongi.mobile.feature.auth.domain.model.RegisterEmailValidationError
import com.belongi.mobile.feature.auth.domain.model.RegisterFailure
import com.belongi.mobile.feature.auth.domain.model.RegisterPasswordValidationError
import com.belongi.mobile.feature.auth.domain.model.RegisterResult
import com.belongi.mobile.feature.auth.domain.usecase.RegisterUseCase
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
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _events = Channel<RegisterNavigationEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onFullNameChanged(value: String) {
        _uiState.update { it.copy(fullName = value, fullNameErrorRes = null, banner = null) }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, emailErrorRes = null, banner = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, passwordErrorRes = null, banner = null) }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordErrorRes = null, banner = null) }
    }

    fun onPhoneNumberChanged(value: String) {
        _uiState.update { it.copy(phoneNumber = value, phoneNumberErrorRes = null, banner = null) }
    }

    fun onAcceptedTermsChanged(checked: Boolean) {
        _uiState.update { it.copy(acceptedTerms = checked, termsErrorRes = null, banner = null) }
    }

    fun onCreateAccountClicked() {
        val snapshot = _uiState.value
        if (snapshot.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    fullNameErrorRes = null,
                    emailErrorRes = null,
                    passwordErrorRes = null,
                    confirmPasswordErrorRes = null,
                    phoneNumberErrorRes = null,
                    termsErrorRes = null,
                    banner = null
                )
            }

            when (
                val result = registerUseCase(
                    fullName = snapshot.fullName,
                    email = snapshot.email,
                    password = snapshot.password,
                    confirmPassword = snapshot.confirmPassword,
                    phoneNumber = snapshot.phoneNumber,
                    acceptedTerms = snapshot.acceptedTerms
                )
            ) {
                is RegisterResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, password = "", confirmPassword = "") }
                    _events.send(RegisterNavigationEvent.NavigateToLogin(result.email))
                }

                is RegisterResult.ValidationError -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            fullNameErrorRes = result.fullNameError?.toStringRes(),
                            emailErrorRes = result.emailError?.toStringRes(),
                            passwordErrorRes = result.passwordError?.toStringRes(),
                            confirmPasswordErrorRes = result.confirmPasswordError?.toStringRes(),
                            phoneNumberErrorRes = result.phoneNumberError?.toStringRes(),
                            termsErrorRes = if (result.termsNotAccepted) {
                                R.string.register_error_terms_required
                            } else {
                                null
                            }
                        )
                    }
                }

                is RegisterResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            emailErrorRes = if (result.reason == RegisterFailure.EMAIL_ALREADY_EXISTS) {
                                R.string.register_error_email_exists
                            } else {
                                null
                            },
                            banner = RegisterBannerMessage(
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
    private fun FullNameValidationError.toStringRes(): Int = when (this) {
        FullNameValidationError.REQUIRED -> R.string.register_error_full_name_required
        FullNameValidationError.TOO_LONG -> R.string.register_error_full_name_too_long
    }

    @StringRes
    private fun RegisterEmailValidationError.toStringRes(): Int = when (this) {
        RegisterEmailValidationError.REQUIRED -> R.string.login_error_email_required
        RegisterEmailValidationError.INVALID_FORMAT -> R.string.login_error_email_invalid
        RegisterEmailValidationError.TOO_LONG -> R.string.register_error_email_too_long
    }

    @StringRes
    private fun RegisterPasswordValidationError.toStringRes(): Int = when (this) {
        RegisterPasswordValidationError.REQUIRED -> R.string.login_error_password_required
        RegisterPasswordValidationError.TOO_SHORT -> R.string.login_error_password_too_short
        RegisterPasswordValidationError.TOO_LONG -> R.string.login_error_password_too_long
        RegisterPasswordValidationError.MISSING_NUMBER -> R.string.register_error_password_missing_number
    }

    @StringRes
    private fun ConfirmPasswordValidationError.toStringRes(): Int = when (this) {
        ConfirmPasswordValidationError.REQUIRED -> R.string.register_error_confirm_password_required
        ConfirmPasswordValidationError.MISMATCH -> R.string.register_error_passwords_mismatch
    }

    @StringRes
    private fun PhoneNumberValidationError.toStringRes(): Int = when (this) {
        PhoneNumberValidationError.TOO_LONG -> R.string.register_error_phone_too_long
    }

    @StringRes
    private fun RegisterFailure.toStringRes(): Int = when (this) {
        RegisterFailure.EMAIL_ALREADY_EXISTS -> R.string.register_error_email_exists
        RegisterFailure.INVALID_INPUT -> R.string.register_error_invalid_input
        RegisterFailure.NETWORK -> R.string.login_error_network
        RegisterFailure.SERVER -> R.string.login_error_server
        RegisterFailure.CONFIGURATION -> R.string.login_error_configuration
    }
}
