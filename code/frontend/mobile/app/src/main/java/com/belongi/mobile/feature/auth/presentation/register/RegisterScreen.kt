package com.belongi.mobile.feature.auth.presentation.register

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.belongi.mobile.R
import com.belongi.mobile.ui.components.AppAlertBanner
import com.belongi.mobile.ui.components.AppAuthFooterLink
import com.belongi.mobile.ui.components.AppBannerVariant
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
import com.belongi.mobile.ui.components.AppCheckboxRow
import com.belongi.mobile.ui.components.AppTextField
import com.belongi.mobile.ui.components.AuthCornerDecor
import com.belongi.mobile.ui.components.AuthHeroHeader
import com.belongi.mobile.ui.layout.AppAuthSplitLayout
import com.belongi.mobile.ui.layout.LocalAppWindowSize
import com.belongi.mobile.ui.layout.ProvideAppWindowSize
import com.belongi.mobile.ui.theme.BelongiTheme

@Composable
fun RegisterRoute(
    onRegisterSuccess: (registeredEmail: String) -> Unit,
    onSignInClick: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is RegisterNavigationEvent.NavigateToLogin -> onRegisterSuccess(event.registeredEmail)
            }
        }
    }

    RegisterScreen(
        uiState = uiState,
        onFullNameChanged = viewModel::onFullNameChanged,
        onEmailChanged = viewModel::onEmailChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onConfirmPasswordChanged = viewModel::onConfirmPasswordChanged,
        onPhoneNumberChanged = viewModel::onPhoneNumberChanged,
        onAcceptedTermsChanged = viewModel::onAcceptedTermsChanged,
        onCreateAccountClick = viewModel::onCreateAccountClicked,
        onSignInClick = onSignInClick
    )
}

@Composable
fun RegisterScreen(
    uiState: RegisterUiState,
    onFullNameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onPhoneNumberChanged: (String) -> Unit,
    onAcceptedTermsChanged: (Boolean) -> Unit,
    onCreateAccountClick: () -> Unit,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val colorScheme = MaterialTheme.colorScheme
    val windowSize = LocalAppWindowSize.current

    val formBody: @Composable (Modifier) -> Unit = { bodyModifier ->
        Column(
            modifier = bodyModifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, top = 20.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AuthHeroHeader(
                title = stringResource(R.string.register_title),
                subtitle = stringResource(R.string.register_subtitle),
                logoSize = 60.dp
            )

            if (uiState.banner != null) {
                AppAlertBanner(
                    message = stringResource(uiState.banner.messageRes),
                    variant = uiState.banner.variant
                )
            }

            AppTextField(
                value = uiState.fullName,
                onValueChange = onFullNameChanged,
                label = stringResource(R.string.register_full_name_label),
                placeholder = stringResource(R.string.register_full_name_placeholder),
                leadingIcon = painterResource(R.drawable.ic_user_round),
                errorMessage = uiState.fullNameErrorRes?.let { stringResource(it) },
                enabled = !uiState.isLoading,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            AppTextField(
                value = uiState.email,
                onValueChange = onEmailChanged,
                label = stringResource(R.string.login_email_label),
                placeholder = stringResource(R.string.login_email_placeholder),
                leadingIcon = painterResource(R.drawable.ic_mail),
                errorMessage = uiState.emailErrorRes?.let { stringResource(it) },
                enabled = !uiState.isLoading,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            AppTextField(
                value = uiState.password,
                onValueChange = onPasswordChanged,
                label = stringResource(R.string.login_password_label),
                placeholder = stringResource(R.string.register_password_placeholder),
                leadingIcon = painterResource(R.drawable.ic_lock),
                isPassword = true,
                supportingText = stringResource(R.string.register_password_hint),
                errorMessage = uiState.passwordErrorRes?.let { stringResource(it) },
                enabled = !uiState.isLoading,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            AppTextField(
                value = uiState.confirmPassword,
                onValueChange = onConfirmPasswordChanged,
                label = stringResource(R.string.register_confirm_password_label),
                placeholder = stringResource(R.string.register_confirm_password_placeholder),
                leadingIcon = painterResource(R.drawable.ic_lock),
                isPassword = true,
                errorMessage = uiState.confirmPasswordErrorRes?.let { stringResource(it) },
                enabled = !uiState.isLoading,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            AppTextField(
                value = uiState.phoneNumber,
                onValueChange = onPhoneNumberChanged,
                label = stringResource(R.string.register_phone_label),
                placeholder = stringResource(R.string.register_phone_placeholder),
                leadingIcon = painterResource(R.drawable.ic_phone),
                errorMessage = uiState.phoneNumberErrorRes?.let { stringResource(it) },
                enabled = !uiState.isLoading,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        onCreateAccountClick()
                    }
                )
            )

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                AppCheckboxRow(
                    checked = uiState.acceptedTerms,
                    onCheckedChange = onAcceptedTermsChanged,
                    label = stringResource(R.string.register_accept_terms),
                    enabled = !uiState.isLoading
                )
                if (uiState.termsErrorRes != null) {
                    Text(
                        text = stringResource(uiState.termsErrorRes),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = colorScheme.error
                    )
                }
            }

            AppButton(
                text = stringResource(R.string.register_submit_button),
                onClick = {
                    focusManager.clearFocus()
                    onCreateAccountClick()
                },
                modifier = Modifier.fillMaxWidth(),
                variant = AppButtonVariant.PRIMARY,
                leadingIcon = painterResource(R.drawable.ic_user_plus),
                isLoading = uiState.isLoading
            )

            Spacer(modifier = Modifier.weight(1f).height(4.dp))

            AppAuthFooterLink(
                promptText = stringResource(R.string.register_already_have_account),
                actionText = stringResource(R.string.register_sign_in_link),
                onActionClick = onSignInClick
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colorScheme.background
    ) { innerPadding ->
        when {
            windowSize.isExpanded -> {
                AppAuthSplitLayout(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        formBody(Modifier.padding(innerPadding))
                        IconButton(
                            onClick = onSignInClick,
                            enabled = !uiState.isLoading,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(innerPadding)
                                .padding(start = 8.dp, top = 8.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_left),
                                contentDescription = stringResource(R.string.cd_navigate_back),
                                modifier = Modifier.size(22.dp),
                                tint = colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            windowSize.isMedium -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    AuthCornerDecor(modifier = Modifier.fillMaxSize())
                    formBody(
                        Modifier
                            .align(Alignment.Center)
                            .padding(innerPadding)
                            .widthIn(max = 440.dp)
                    )
                    IconButton(
                        onClick = onSignInClick,
                        enabled = !uiState.isLoading,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(innerPadding)
                            .padding(start = 8.dp, top = 8.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_left),
                            contentDescription = stringResource(R.string.cd_navigate_back),
                            modifier = Modifier.size(22.dp),
                            tint = colorScheme.onBackground
                        )
                    }
                }
            }

            else -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    AuthCornerDecor(modifier = Modifier.fillMaxSize())
                    formBody(Modifier.padding(innerPadding))
                    IconButton(
                        onClick = onSignInClick,
                        enabled = !uiState.isLoading,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(innerPadding)
                            .padding(start = 8.dp, top = 8.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_left),
                            contentDescription = stringResource(R.string.cd_navigate_back),
                            modifier = Modifier.size(22.dp),
                            tint = colorScheme.onBackground
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Register — Phone Light", showBackground = true, heightDp = 844, widthDp = 390)
@Preview(
    name = "Register — Phone Dark",
    showBackground = true,
    heightDp = 844,
    widthDp = 390,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(name = "Register — Tablet Portrait", showBackground = true, widthDp = 820, heightDp = 1180)
@Preview(name = "Register — Tablet Landscape Light", showBackground = true, widthDp = 1180, heightDp = 820)
@Preview(
    name = "Register — Tablet Landscape Dark",
    showBackground = true,
    widthDp = 1180,
    heightDp = 820,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun RegisterScreenPreview() {
    BelongiTheme {
        ProvideAppWindowSize {
            RegisterScreen(
                uiState = RegisterUiState(
                    fullName = "Sachin Prabash",
                    email = "sachin@belongi.app",
                    phoneNumber = "+94 77 123 4567",
                    acceptedTerms = true
                ),
                onFullNameChanged = {},
                onEmailChanged = {},
                onPasswordChanged = {},
                onConfirmPasswordChanged = {},
                onPhoneNumberChanged = {},
                onAcceptedTermsChanged = {},
                onCreateAccountClick = {},
                onSignInClick = {}
            )
        }
    }
}

@Preview(name = "Register Error — Light", showBackground = true, heightDp = 844, widthDp = 390)
@Preview(
    name = "Register Error — Dark",
    showBackground = true,
    heightDp = 844,
    widthDp = 390,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun RegisterScreenErrorPreview() {
    BelongiTheme {
        RegisterScreen(
            uiState = RegisterUiState(
                fullName = "",
                email = "sachin@belongi.app",
                password = "password",
                confirmPassword = "different",
                phoneNumber = "012345678901234567890",
                acceptedTerms = false,
                fullNameErrorRes = R.string.register_error_full_name_required,
                passwordErrorRes = R.string.register_error_password_missing_number,
                confirmPasswordErrorRes = R.string.register_error_passwords_mismatch,
                phoneNumberErrorRes = R.string.register_error_phone_too_long,
                termsErrorRes = R.string.register_error_terms_required,
                banner = RegisterBannerMessage(
                    messageRes = R.string.register_error_email_exists,
                    variant = AppBannerVariant.ERROR
                )
            ),
            onFullNameChanged = {},
            onEmailChanged = {},
            onPasswordChanged = {},
            onConfirmPasswordChanged = {},
            onPhoneNumberChanged = {},
            onAcceptedTermsChanged = {},
            onCreateAccountClick = {},
            onSignInClick = {}
        )
    }
}
