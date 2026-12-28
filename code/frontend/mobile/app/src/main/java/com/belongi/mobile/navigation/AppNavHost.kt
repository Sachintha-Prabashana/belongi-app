package com.belongi.mobile.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.belongi.mobile.R
import com.belongi.mobile.feature.admin.presentation.shell.AdminShellRoute
import com.belongi.mobile.feature.auth.domain.model.AuthSessionStatus
import com.belongi.mobile.feature.auth.presentation.login.LoginRoute
import com.belongi.mobile.feature.auth.presentation.register.RegisterRoute
import com.belongi.mobile.ui.components.AppBrandMark
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
import com.belongi.mobile.ui.components.AppTopBar

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    sessionViewModel: AppSessionViewModel = hiltViewModel()
) {
    val sessionStatus by sessionViewModel.sessionStatus.collectAsStateWithLifecycle()

    if (sessionStatus is AuthSessionStatus.Loading) {
        Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AppBrandMark(size = 56.dp)
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        return
    }

    val navController = rememberNavController()
    val currentUser = (sessionStatus as? AuthSessionStatus.Authenticated)?.user
    val startDestination: Any = when {
        currentUser == null -> LoginDest()
        currentUser.isAdmin -> AdminDest
        else -> HomeDest
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable<LoginDest> { backStackEntry ->
            val route = backStackEntry.toRoute<LoginDest>()
            LoginRoute(
                prefillEmail = route.prefillEmail,
                showRegisteredBanner = route.showRegisteredBanner,
                onLoginSuccess = {
                    val loggedInUser =
                        (sessionViewModel.sessionStatus.value as? AuthSessionStatus.Authenticated)?.user
                    val target: Any = if (loggedInUser?.isAdmin == true) AdminDest else HomeDest
                    navController.navigate(target) {
                        popUpTo<LoginDest> { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onForgotPasswordClick = { navController.navigate(ForgotPasswordDest) },
                onCreateAccountClick = { navController.navigate(RegisterDest) }
            )
        }

        composable<RegisterDest> {
            RegisterRoute(
                onRegisterSuccess = { registeredEmail ->
                    navController.navigate(
                        LoginDest(
                            prefillEmail = registeredEmail,
                            showRegisteredBanner = true
                        )
                    ) {
                        popUpTo<LoginDest> { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onSignInClick = { navController.popBackStack() }
            )
        }

        composable<AdminDest> {
            AdminShellRoute(
                onSwitchToUserView = { navController.navigate(HomeDest) },
                onSignedOut = {
                    navController.navigate(LoginDest()) {
                        popUpTo<AdminDest> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<HomeDest> {
            val user = (sessionStatus as? AuthSessionStatus.Authenticated)?.user
            Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AppBrandMark(size = 56.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (user != null) {
                            stringResource(R.string.home_welcome_user, user.fullName)
                        } else {
                            stringResource(R.string.home_dashboard_title)
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (user != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (user?.isAdmin == true && navController.previousBackStackEntry != null) {
                        Spacer(modifier = Modifier.height(20.dp))
                        AppButton(
                            text = stringResource(R.string.home_return_to_admin),
                            onClick = { navController.popBackStack() },
                            modifier = Modifier.fillMaxWidth(),
                            variant = AppButtonVariant.SECONDARY
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    AppButton(
                        text = stringResource(R.string.home_sign_out),
                        onClick = {
                            sessionViewModel.signOut()
                            navController.navigate(LoginDest()) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        variant = AppButtonVariant.DESTRUCTIVE
                    )
                }
            }
        }

        composable<ForgotPasswordDest> {
            PlaceholderAuthSubScreen(
                title = stringResource(R.string.forgot_password_screen_title),
                subtitle = stringResource(R.string.forgot_password_placeholder_message),
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun PlaceholderAuthSubScreen(
    title: String,
    subtitle: String,
    onBackClick: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar(title = title, onBackClick = onBackClick) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
