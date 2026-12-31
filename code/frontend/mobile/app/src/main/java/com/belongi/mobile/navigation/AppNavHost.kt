package com.belongi.mobile.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.belongi.mobile.feature.claim.presentation.detail.ClaimDetailRoute
import com.belongi.mobile.feature.claim.presentation.itemclaims.ItemClaimsRoute
import com.belongi.mobile.feature.claim.presentation.submit.SubmitClaimRoute
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.presentation.detail.ItemDetailRoute
import com.belongi.mobile.feature.item.presentation.explore.ExploreInitialFilter
import com.belongi.mobile.feature.item.presentation.explore.ExploreRoute
import com.belongi.mobile.feature.item.presentation.report.ReportFormMode
import com.belongi.mobile.feature.item.presentation.report.ReportItemRoute
import com.belongi.mobile.feature.user.presentation.shell.ReportIntentType
import com.belongi.mobile.feature.user.presentation.shell.UserShellRoute
import com.belongi.mobile.ui.components.AppBrandMark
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
                onOpenItemDetail = { itemId ->
                    navController.navigate(ItemDetailDest(itemId = itemId))
                },
                onSignedOut = {
                    navController.navigate(LoginDest()) {
                        popUpTo<AdminDest> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<HomeDest> { backStackEntry ->
            val refreshNeeded by backStackEntry.savedStateHandle
                .getStateFlow(NAV_KEY_ITEMS_REFRESH_NEEDED, false)
                .collectAsStateWithLifecycle()
            var itemsRefreshSignal by rememberSaveable { mutableIntStateOf(0) }

            LaunchedEffect(refreshNeeded) {
                if (refreshNeeded) {
                    backStackEntry.savedStateHandle[NAV_KEY_ITEMS_REFRESH_NEEDED] = false
                    itemsRefreshSignal++
                }
            }

            UserShellRoute(
                canReturnToAdmin = navController.previousBackStackEntry != null,
                itemsRefreshSignal = itemsRefreshSignal,
                onReturnToAdminClick = { navController.popBackStack() },
                onStartReport = { intentType ->
                    val wireType = when (intentType) {
                        ReportIntentType.LOST -> ItemType.LOST.name
                        ReportIntentType.FOUND -> ItemType.FOUND.name
                    }
                    navController.navigate(ReportItemDest(itemType = wireType))
                },
                onOpenExplore = { type, categoryId, city ->
                    navController.navigate(
                        ExploreDest(
                            initialType = type?.name,
                            initialCategoryId = categoryId,
                            initialCity = city
                        )
                    )
                },
                onOpenItemDetail = { itemId ->
                    navController.navigate(ItemDetailDest(itemId = itemId))
                },
                onOpenClaimDetail = { claimId ->
                    navController.navigate(ClaimDetailDest(claimId = claimId))
                },
                onSignedOut = {
                    navController.navigate(LoginDest()) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<ExploreDest> { backStackEntry ->
            val route = backStackEntry.toRoute<ExploreDest>()
            val refreshNeeded by backStackEntry.savedStateHandle
                .getStateFlow(NAV_KEY_ITEMS_REFRESH_NEEDED, false)
                .collectAsStateWithLifecycle()
            var exploreRefreshSignal by rememberSaveable { mutableIntStateOf(0) }

            LaunchedEffect(refreshNeeded) {
                if (refreshNeeded) {
                    backStackEntry.savedStateHandle[NAV_KEY_ITEMS_REFRESH_NEEDED] = false
                    exploreRefreshSignal++
                    runCatching { navController.getBackStackEntry<HomeDest>() }
                        .getOrNull()
                        ?.savedStateHandle
                        ?.set(NAV_KEY_ITEMS_REFRESH_NEEDED, true)
                }
            }

            ExploreRoute(
                initialFilter = ExploreInitialFilter(
                    type = route.initialType?.let { ItemType.fromWire(it) },
                    categoryId = route.initialCategoryId,
                    city = route.initialCity,
                    query = route.initialQuery
                ),
                refreshSignal = exploreRefreshSignal,
                onBackClick = { navController.popBackStack() },
                onItemClick = { itemId ->
                    navController.navigate(ItemDetailDest(itemId = itemId))
                }
            )
        }

        composable<ReportItemDest> { backStackEntry ->
            val route = backStackEntry.toRoute<ReportItemDest>()
            val itemType = ItemType.fromWire(route.itemType)
            ReportItemRoute(
                mode = ReportFormMode.Create(itemType),
                onBackClick = { navController.popBackStack() },
                onViewSubmittedReport = { createdId ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(NAV_KEY_ITEMS_REFRESH_NEEDED, true)
                    navController.navigate(ItemDetailDest(itemId = createdId)) {
                        popUpTo<ReportItemDest> { inclusive = true }
                    }
                },
                onBackToHome = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(NAV_KEY_ITEMS_REFRESH_NEEDED, true)
                    navController.popBackStack()
                },
                onEditCompleted = { navController.popBackStack() }
            )
        }

        composable<EditItemDest> { backStackEntry ->
            val route = backStackEntry.toRoute<EditItemDest>()
            ReportItemRoute(
                mode = ReportFormMode.Edit(route.itemId),
                onBackClick = { navController.popBackStack() },
                onViewSubmittedReport = { navController.popBackStack() },
                onBackToHome = { navController.popBackStack() },
                onEditCompleted = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(NAV_KEY_ITEM_EDITED, true)
                    runCatching { navController.getBackStackEntry<HomeDest>() }
                        .getOrNull()
                        ?.savedStateHandle
                        ?.set(NAV_KEY_ITEMS_REFRESH_NEEDED, true)
                    navController.popBackStack()
                }
            )
        }

        composable<ItemDetailDest> { backStackEntry ->
            val route = backStackEntry.toRoute<ItemDetailDest>()
            val refreshAfterEdit by backStackEntry.savedStateHandle
                .getStateFlow(NAV_KEY_ITEM_EDITED, false)
                .collectAsStateWithLifecycle()
            val refreshClaims by backStackEntry.savedStateHandle
                .getStateFlow(NAV_KEY_CLAIMS_REFRESH_NEEDED, false)
                .collectAsStateWithLifecycle()

            ItemDetailRoute(
                itemId = route.itemId,
                refreshAfterEdit = refreshAfterEdit,
                refreshClaimsSignal = refreshClaims,
                onConsumedRefreshAfterEdit = {
                    backStackEntry.savedStateHandle[NAV_KEY_ITEM_EDITED] = false
                },
                onConsumedRefreshClaims = {
                    backStackEntry.savedStateHandle[NAV_KEY_CLAIMS_REFRESH_NEEDED] = false
                },
                onBackClick = {
                    runCatching { navController.getBackStackEntry<HomeDest>() }
                        .getOrNull()
                        ?.savedStateHandle
                        ?.set(NAV_KEY_ITEMS_REFRESH_NEEDED, true)
                    navController.popBackStack()
                },
                onEditClick = { id ->
                    navController.navigate(EditItemDest(itemId = id))
                },
                onClaimItemClick = { id, title, city ->
                    navController.navigate(
                        SubmitClaimDest(
                            itemId = id,
                            itemTitle = title,
                            itemCity = city
                        )
                    )
                },
                onOpenItemClaimsClick = { id, title ->
                    navController.navigate(
                        ItemClaimsDest(
                            itemId = id,
                            itemTitle = title
                        )
                    )
                },
                onItemDeleted = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(NAV_KEY_ITEMS_REFRESH_NEEDED, true)
                    navController.popBackStack()
                }
            )
        }

        composable<SubmitClaimDest> { backStackEntry ->
            val route = backStackEntry.toRoute<SubmitClaimDest>()
            SubmitClaimRoute(
                itemId = route.itemId,
                itemTitle = route.itemTitle,
                itemCity = route.itemCity,
                onBackClick = { navController.popBackStack() },
                onClaimSubmitted = { createdClaimId ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(NAV_KEY_CLAIMS_REFRESH_NEEDED, true)
                    runCatching { navController.getBackStackEntry<HomeDest>() }
                        .getOrNull()
                        ?.savedStateHandle
                        ?.set(NAV_KEY_ITEMS_REFRESH_NEEDED, true)
                    navController.navigate(ClaimDetailDest(claimId = createdClaimId)) {
                        popUpTo<SubmitClaimDest> { inclusive = true }
                    }
                }
            )
        }

        composable<ItemClaimsDest> { backStackEntry ->
            val route = backStackEntry.toRoute<ItemClaimsDest>()
            val refreshNeeded by backStackEntry.savedStateHandle
                .getStateFlow(NAV_KEY_CLAIMS_REFRESH_NEEDED, false)
                .collectAsStateWithLifecycle()
            var claimsRefreshSignal by rememberSaveable { mutableIntStateOf(0) }

            LaunchedEffect(refreshNeeded) {
                if (refreshNeeded) {
                    backStackEntry.savedStateHandle[NAV_KEY_CLAIMS_REFRESH_NEEDED] = false
                    claimsRefreshSignal++
                }
            }

            ItemClaimsRoute(
                itemId = route.itemId,
                itemTitle = route.itemTitle,
                refreshSignal = claimsRefreshSignal,
                onBackClick = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(NAV_KEY_CLAIMS_REFRESH_NEEDED, true)
                    navController.popBackStack()
                },
                onOpenClaimDetail = { claimId ->
                    navController.navigate(ClaimDetailDest(claimId = claimId))
                }
            )
        }

        composable<ClaimDetailDest> { backStackEntry ->
            val route = backStackEntry.toRoute<ClaimDetailDest>()
            ClaimDetailRoute(
                claimId = route.claimId,
                onBackClick = { hasMutatedState ->
                    if (hasMutatedState) {
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set(NAV_KEY_CLAIMS_REFRESH_NEEDED, true)
                        runCatching { navController.getBackStackEntry<HomeDest>() }
                            .getOrNull()
                            ?.savedStateHandle
                            ?.set(NAV_KEY_ITEMS_REFRESH_NEEDED, true)
                    }
                    navController.popBackStack()
                },
                onOpenItemDetail = { itemId ->
                    navController.navigate(ItemDetailDest(itemId = itemId))
                }
            )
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

internal const val NAV_KEY_ITEM_EDITED = "belongi_item_edited"
internal const val NAV_KEY_ITEMS_REFRESH_NEEDED = "belongi_items_refresh_needed"
internal const val NAV_KEY_CLAIMS_REFRESH_NEEDED = "belongi_claims_refresh_needed"
