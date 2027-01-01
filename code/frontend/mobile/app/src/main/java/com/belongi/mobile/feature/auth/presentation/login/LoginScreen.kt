package com.belongi.mobile.feature.auth.presentation.login

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
import com.belongi.mobile.ui.components.AppLabeledDivider
import com.belongi.mobile.ui.components.AppTextField
import com.belongi.mobile.ui.components.AuthCornerDecor
import com.belongi.mobile.ui.components.AuthHeroHeader
import com.belongi.mobile.ui.layout.AppAuthSplitLayout
import com.belongi.mobile.ui.layout.LocalAppWindowSize
import com.belongi.mobile.ui.layout.ProvideAppWindowSize
import com.belongi.mobile.ui.theme.BelongiTheme

@Composable
fun LoginRoute(
    onLoginSuccess: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onCreateAccountClick: () -> Unit,
    prefillEmail: String? = null,
    showRegisteredBanner: Boolean = false,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(prefillEmail, showRegisteredBanner) {
        if (!prefillEmail.isNullOrBlank() || showRegisteredBanner) {
            viewModel.applyPostRegistrationState(
                prefillEmail = prefillEmail,
                showRegisteredBanner = showRegisteredBanner
            )
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                LoginNavigationEvent.NavigateToHome -> onLoginSuccess()
            }
        }
    }

    LoginScreen(
        uiState = uiState,
        onEmailChanged = viewModel::onEmailChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onRememberMeChanged = viewModel::onRememberMeChanged,
        onSignInClick = viewModel::onSignInClicked,
        onGoogleSignInClick = viewModel::onGoogleSignInClicked,
        onForgotPasswordClick = onForgotPasswordClick,
        onCreateAccountClick = onCreateAccountClick
    )
}

@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onRememberMeChanged: (Boolean) -> Unit,
    onSignInClick: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onCreateAccountClick: () -> Unit,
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
                .padding(start = 24.dp, top = 40.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AuthHeroHeader(
                title = stringResource(R.string.login_title),
                subtitle = stringResource(R.string.login_subtitle),
                logoSize = 68.dp
            )

            if (uiState.banner != null) {
                AppAlertBanner(
                    message = stringResource(uiState.banner.messageRes),
                    variant = uiState.banner.variant
                )
            }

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
                placeholder = stringResource(R.string.login_password_placeholder),
                leadingIcon = painterResource(R.drawable.ic_lock),
                isPassword = true,
                errorMessage = uiState.passwordErrorRes?.let { stringResource(it) },
                enabled = !uiState.isLoading,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        onSignInClick()
                    }
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppCheckboxRow(
                    checked = uiState.rememberMe,
                    onCheckedChange = onRememberMeChanged,
                    label = stringResource(R.string.login_remember_me),
                    enabled = !uiState.isLoading
                )

                Text(
                    text = stringResource(R.string.login_forgot_password),
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.extraSmall)
                        .clickable(
                            enabled = !uiState.isLoading,
                            role = Role.Button,
                            onClick = onForgotPasswordClick
                        )
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colorScheme.primary
                )
            }

            AppButton(
                text = stringResource(R.string.login_sign_in_button),
                onClick = {
                    focusManager.clearFocus()
                    onSignInClick()
                },
                modifier = Modifier.fillMaxWidth(),
                variant = AppButtonVariant.PRIMARY,
                leadingIcon = painterResource(R.drawable.ic_log_in),
                isLoading = uiState.isLoading
            )

            AppLabeledDivider(
                label = stringResource(R.string.login_or_continue_with),
                modifier = Modifier.padding(top = 4.dp)
            )

            AppButton(
                text = stringResource(R.string.login_continue_with_google),
                onClick = onGoogleSignInClick,
                modifier = Modifier.fillMaxWidth(),
                variant = AppButtonVariant.SECONDARY,
                leadingIcon = painterResource(R.drawable.ic_google),
                leadingIconTint = Color.Unspecified,
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.weight(1f).height(8.dp))

            AppAuthFooterLink(
                promptText = stringResource(R.string.login_new_to_belongi),
                actionText = stringResource(R.string.login_create_account),
                onActionClick = onCreateAccountClick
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
                    formBody(Modifier.padding(innerPadding))
                }
            }

            windowSize.isMedium -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    AuthCornerDecor(modifier = Modifier.fillMaxSize())
                    formBody(
                        Modifier
                            .padding(innerPadding)
                            .widthIn(max = 440.dp)
                    )
                }
            }

            else -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    AuthCornerDecor(modifier = Modifier.fillMaxSize())
                    formBody(Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Preview(name = "Login — Phone Light", showBackground = true, heightDp = 844, widthDp = 390)
@Preview(
    name = "Login — Phone Dark",
    showBackground = true,
    heightDp = 844,
    widthDp = 390,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(name = "Login — Tablet Portrait", showBackground = true, widthDp = 820, heightDp = 1180)
@Preview(name = "Login — Tablet Landscape Light", showBackground = true, widthDp = 1180, heightDp = 820)
@Preview(
    name = "Login — Tablet Landscape Dark",
    showBackground = true,
    widthDp = 1180,
    heightDp = 820,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun LoginScreenPreview() {
    BelongiTheme {
        ProvideAppWindowSize {
            LoginScreen(
                uiState = LoginUiState(email = "sachin@belongi.app", rememberMe = true),
                onEmailChanged = {},
                onPasswordChanged = {},
                onRememberMeChanged = {},
                onSignInClick = {},
                onGoogleSignInClick = {},
                onForgotPasswordClick = {},
                onCreateAccountClick = {}
            )
        }
    }
}

@Preview(name = "Login Error — Light", showBackground = true, heightDp = 844, widthDp = 390)
@Preview(
    name = "Login Error — Dark",
    showBackground = true,
    heightDp = 844,
    widthDp = 390,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun LoginScreenErrorPreview() {
    BelongiTheme {
        LoginScreen(
            uiState = LoginUiState(
                email = "sachin@belongi.app",
                password = "short",
                emailErrorRes = R.string.login_error_email_invalid,
                passwordErrorRes = R.string.login_error_password_too_short,
                banner = LoginBannerMessage(
                    messageRes = R.string.login_error_invalid_credentials,
                    variant = AppBannerVariant.ERROR
                )
            ),
            onEmailChanged = {},
            onPasswordChanged = {},
            onRememberMeChanged = {},
            onSignInClick = {},
            onGoogleSignInClick = {},
            onForgotPasswordClick = {},
            onCreateAccountClick = {}
        )
    }
}
