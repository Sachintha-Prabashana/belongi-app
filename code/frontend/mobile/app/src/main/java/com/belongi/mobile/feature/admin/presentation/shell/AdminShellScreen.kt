package com.belongi.mobile.feature.admin.presentation.shell

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.belongi.mobile.R
import com.belongi.mobile.feature.admin.category.presentation.AdminCategoriesRoute
import com.belongi.mobile.feature.admin.domain.usecase.GetAdminOverviewUseCase
import com.belongi.mobile.feature.admin.item.presentation.AdminItemsRoute
import com.belongi.mobile.feature.admin.presentation.navigation.AdminDestination
import com.belongi.mobile.feature.admin.presentation.navigation.AdminDrawerGroup
import com.belongi.mobile.feature.admin.presentation.overview.AdminOverviewScreen
import com.belongi.mobile.feature.admin.presentation.overview.toUiModel
import com.belongi.mobile.ui.components.AppBottomNavBar
import com.belongi.mobile.ui.components.AppBottomNavItem
import com.belongi.mobile.ui.components.AppDrawerItem
import com.belongi.mobile.ui.components.AppDrawerSection
import com.belongi.mobile.ui.components.AppNavigationDrawer
import com.belongi.mobile.ui.components.AppWorkspaceTopBar
import com.belongi.mobile.ui.layout.AppNavEntry
import com.belongi.mobile.ui.layout.AppNavSection
import com.belongi.mobile.ui.layout.AppNavigationRail
import com.belongi.mobile.ui.layout.AppPermanentSidebar
import com.belongi.mobile.ui.layout.LocalAppWindowSize
import com.belongi.mobile.ui.layout.ProvideAppWindowSize
import com.belongi.mobile.ui.theme.BelongiTheme
import kotlinx.coroutines.launch

@Composable
fun AdminShellRoute(
    onSwitchToUserView: () -> Unit,
    onOpenItemDetail: (Long) -> Unit = {},
    onSignedOut: () -> Unit,
    viewModel: AdminShellViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                AdminShellEvent.SignedOut -> onSignedOut()
            }
        }
    }

    AdminShellScreen(
        uiState = uiState,
        onDestinationSelected = viewModel::onDestinationSelected,
        onCategoriesCountUpdated = viewModel::onCategoriesCountUpdated,
        onRefreshCategoriesClick = viewModel::onRefreshCategoriesRequested,
        onRefreshItemsClick = viewModel::onRefreshItemsRequested,
        onOpenItemDetail = onOpenItemDetail,
        onSwitchToUserViewClick = onSwitchToUserView,
        onSignOutClick = viewModel::onSignOutClicked
    )
}

@Composable
fun AdminShellScreen(
    uiState: AdminShellUiState,
    onDestinationSelected: (AdminDestination) -> Unit,
    onCategoriesCountUpdated: (Int) -> Unit = {},
    onRefreshCategoriesClick: () -> Unit = {},
    onRefreshItemsClick: () -> Unit = {},
    onOpenItemDetail: (Long) -> Unit = {},
    onSwitchToUserViewClick: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val current = uiState.selectedDestination
    val windowSize = LocalAppWindowSize.current

    BackHandler(enabled = drawerState.isOpen || current != AdminDestination.OVERVIEW) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            onDestinationSelected(AdminDestination.OVERVIEW)
        }
    }

    val bottomItems = AdminDestination.bottomTabs.map { tab ->
        AppBottomNavItem(
            id = tab.routeKey,
            label = stringResource(tab.labelRes),
            icon = painterResource(tab.iconRes),
            isSelected = current == tab,
            badgeText = if (tab == AdminDestination.CLAIMS && uiState.pendingClaimsCount > 0) {
                uiState.pendingClaimsCount.toString()
            } else {
                null
            }
        )
    }

    val railItems = AdminDestination.bottomTabs.map { tab ->
        AppNavEntry(
            id = tab.routeKey,
            label = stringResource(tab.labelRes),
            icon = painterResource(tab.iconRes),
            isSelected = current == tab,
            badgeText = if (tab == AdminDestination.CLAIMS && uiState.pendingClaimsCount > 0) {
                uiState.pendingClaimsCount.toString()
            } else {
                null
            },
            isUrgentBadge = tab == AdminDestination.CLAIMS && uiState.pendingClaimsCount > 0
        )
    }

    val drawerSections = AdminDrawerGroup.entries.map { group ->
        val destItems = AdminDestination.entries
            .filter { it.drawerGroup == group }
            .map { dest ->
                AppDrawerItem(
                    id = dest.routeKey,
                    label = stringResource(dest.labelRes),
                    icon = painterResource(dest.iconRes),
                    isSelected = current == dest,
                    badgeText = when (dest) {
                        AdminDestination.CATEGORIES -> uiState.categoriesCount.takeIf { it > 0 }?.toString()
                        AdminDestination.CLAIMS -> uiState.pendingClaimsCount.takeIf { it > 0 }?.toString()
                        else -> null
                    },
                    isUrgentBadge = dest == AdminDestination.CLAIMS && uiState.pendingClaimsCount > 0
                )
            }

        val itemsWithWorkspaceToggle = if (group == AdminDrawerGroup.WORKSPACE) {
            listOf(
                AppDrawerItem(
                    id = AdminDestination.ACTION_SWITCH_TO_USER_VIEW,
                    label = stringResource(R.string.admin_drawer_switch_user_view),
                    icon = painterResource(R.drawable.ic_eye)
                )
            ) + destItems
        } else {
            destItems
        }

        AppDrawerSection(
            title = stringResource(group.titleRes),
            items = itemsWithWorkspaceToggle
        )
    }

    val sidebarSections = drawerSections.map { sec ->
        AppNavSection(
            title = sec.title,
            items = sec.items.map { item ->
                AppNavEntry(
                    id = item.id,
                    label = item.label,
                    icon = item.icon,
                    isSelected = item.isSelected,
                    badgeText = item.badgeText,
                    isUrgentBadge = item.isUrgentBadge
                )
            }
        )
    }

    val handleAdminNavClick: (String) -> Unit = { clickedId ->
        if (clickedId == AdminDestination.ACTION_SWITCH_TO_USER_VIEW) {
            onSwitchToUserViewClick()
        } else {
            AdminDestination.fromRouteKey(clickedId)?.let(onDestinationSelected)
        }
    }

    val adminScaffold: @Composable (Modifier, Boolean, Boolean) -> Unit = { scaffoldMod, showMenuIcon, showBottomBar ->
        Scaffold(
            modifier = scaffoldMod,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                val isCategories = current == AdminDestination.CATEGORIES
                val isItems = current == AdminDestination.ITEMS
                val isRefreshable = isCategories || isItems
                AppWorkspaceTopBar(
                    title = stringResource(current.topBarTitleRes),
                    subtitle = stringResource(current.topBarSubtitleRes),
                    badgeText = stringResource(R.string.admin_badge_label),
                    navigationIcon = if (showMenuIcon) painterResource(R.drawable.ic_menu) else null,
                    navigationContentDescription = if (showMenuIcon) stringResource(R.string.cd_admin_open_drawer) else null,
                    onNavigationClick = if (showMenuIcon) ({ scope.launch { drawerState.open() } }) else null,
                    actionIcon = painterResource(
                        if (isRefreshable) R.drawable.ic_refresh_cw else R.drawable.ic_bell
                    ),
                    actionContentDescription = stringResource(
                        when {
                            isCategories -> R.string.cd_admin_refresh_categories
                            isItems -> R.string.cd_admin_refresh_items
                            else -> R.string.cd_admin_notifications
                        }
                    ),
                    showActionUnreadDot = current == AdminDestination.OVERVIEW,
                    onActionClick = when {
                        isCategories -> onRefreshCategoriesClick
                        isItems -> onRefreshItemsClick
                        else -> null
                    }
                )
            },
            bottomBar = {
                if (showBottomBar) {
                    AppBottomNavBar(
                        items = bottomItems,
                        onItemSelected = { key ->
                            AdminDestination.fromRouteKey(key)?.let(onDestinationSelected)
                        }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (current) {
                    AdminDestination.OVERVIEW -> AdminOverviewScreen(overview = uiState.overview)
                    AdminDestination.CATEGORIES -> AdminCategoriesRoute(
                        onCategoriesCountUpdated = onCategoriesCountUpdated,
                        refreshSignal = uiState.categoriesRefreshSignal
                    )
                    AdminDestination.ITEMS -> AdminItemsRoute(
                        refreshSignal = uiState.itemsRefreshSignal,
                        onItemClick = onOpenItemDetail
                    )
                    else -> AdminSectionPlaceholder(destination = current)
                }
            }
        }
    }

    if (windowSize.isExpanded) {
        Row(modifier = modifier.fillMaxSize()) {
            AppPermanentSidebar(
                sidebarWidth = 262.dp,
                headerBadgeText = stringResource(R.string.admin_badge_label),
                identityInitials = uiState.adminInitials,
                identityName = uiState.adminFullName.ifBlank {
                    stringResource(R.string.admin_default_name)
                },
                identitySubtitle = uiState.adminEmail.ifBlank {
                    stringResource(R.string.admin_default_email)
                },
                sections = sidebarSections,
                onItemClick = handleAdminNavClick,
                footerActionLabel = stringResource(R.string.home_sign_out),
                footerActionIcon = painterResource(R.drawable.ic_log_out),
                onFooterActionClick = onSignOutClick
            )
            adminScaffold(Modifier.weight(1f), false, false)
        }
    } else {
        ModalNavigationDrawer(
            modifier = modifier,
            drawerState = drawerState,
            drawerContent = {
                AppNavigationDrawer(
                    profileInitials = uiState.adminInitials,
                    profileName = uiState.adminFullName.ifBlank {
                        stringResource(R.string.admin_default_name)
                    },
                    profileSubtitle = uiState.adminEmail.ifBlank {
                        stringResource(R.string.admin_default_email)
                    },
                    headerBadgeText = stringResource(R.string.admin_badge_label),
                    sections = drawerSections,
                    footerActionLabel = stringResource(R.string.home_sign_out),
                    footerActionIcon = painterResource(R.drawable.ic_log_out),
                    onItemClick = { clickedId ->
                        scope.launch {
                            drawerState.close()
                            handleAdminNavClick(clickedId)
                        }
                    },
                    onFooterActionClick = {
                        scope.launch {
                            drawerState.close()
                            onSignOutClick()
                        }
                    }
                )
            }
        ) {
            if (windowSize.isMedium) {
                Row(modifier = Modifier.fillMaxSize()) {
                    AppNavigationRail(
                        items = railItems,
                        onItemClick = { key ->
                            AdminDestination.fromRouteKey(key)?.let(onDestinationSelected)
                        },
                        topActionIcon = painterResource(R.drawable.ic_menu),
                        topActionContentDescription = stringResource(R.string.cd_admin_open_drawer),
                        isTopActionPrimary = false,
                        onTopActionClick = { scope.launch { drawerState.open() } },
                        footerInitials = uiState.adminInitials
                    )
                    adminScaffold(Modifier.weight(1f), false, false)
                }
            } else {
                adminScaffold(Modifier, true, true)
            }
        }
    }
}

@Composable
private fun AdminSectionPlaceholder(destination: AdminDestination) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                painter = painterResource(destination.iconRes),
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(destination.labelRes),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.admin_tab_placeholder_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(name = "AdminShell — Phone Light", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "AdminShell — Phone Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(name = "AdminShell — Tablet Portrait", showBackground = true, widthDp = 820, heightDp = 1180)
@Preview(name = "AdminShell — Tablet Landscape Light", showBackground = true, widthDp = 1180, heightDp = 820)
@Preview(
    name = "AdminShell — Tablet Landscape Dark",
    showBackground = true,
    widthDp = 1180,
    heightDp = 820,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AdminShellScreenPreview() {
    val summary = GetAdminOverviewUseCase()()
    BelongiTheme {
        ProvideAppWindowSize {
            AdminShellScreen(
                uiState = AdminShellUiState(
                    adminFullName = "Belongi Admin",
                    adminEmail = "admin@belongi.com",
                    adminInitials = "BA",
                    categoriesCount = summary.totalCategoriesCount,
                    pendingClaimsCount = summary.pendingClaimsCount,
                    overview = summary.toUiModel()
                ),
                onDestinationSelected = {},
                onSwitchToUserViewClick = {},
                onSignOutClick = {}
            )
        }
    }
}
