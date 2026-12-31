package com.belongi.mobile.feature.user.presentation.shell

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.belongi.mobile.R
import com.belongi.mobile.feature.category.domain.model.CategoryNode
import com.belongi.mobile.feature.claim.presentation.myclaims.MyClaimsTabRoute
import com.belongi.mobile.feature.home.presentation.HomeTabContent
import com.belongi.mobile.feature.home.presentation.HomeTabRoute
import com.belongi.mobile.feature.home.presentation.HomeUiState
import com.belongi.mobile.feature.item.domain.model.ItemStats
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.presentation.myreports.MyReportsTabRoute
import com.belongi.mobile.feature.user.presentation.navigation.UserDestination
import com.belongi.mobile.ui.components.AppBottomNavItem
import com.belongi.mobile.ui.components.AppBrandRow
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
import com.belongi.mobile.ui.components.AppCenterFabBottomBar
import com.belongi.mobile.ui.components.AppSegmentOption
import com.belongi.mobile.ui.components.AppSegmentedToggle
import com.belongi.mobile.ui.components.AppStatusPill
import com.belongi.mobile.ui.components.AppTopBar
import com.belongi.mobile.ui.theme.BelongiTheme

@Composable
fun UserShellRoute(
    canReturnToAdmin: Boolean = false,
    itemsRefreshSignal: Int = 0,
    onReturnToAdminClick: () -> Unit = {},
    onStartReport: (ReportIntentType) -> Unit = {},
    onOpenExplore: (type: ItemType?, categoryId: Long?, city: String?) -> Unit = { _, _, _ -> },
    onOpenItemDetail: (Long) -> Unit = {},
    onOpenClaimDetail: (Long) -> Unit = {},
    onSignedOut: () -> Unit,
    viewModel: UserShellViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                UserShellEvent.SignedOut -> onSignedOut()
                is UserShellEvent.StartReport -> onStartReport(event.type)
                is UserShellEvent.ShowInfoMessage -> {
                    snackbarHostState.showSnackbar(resources.getString(event.messageRes))
                }
            }
        }
    }

    UserShellScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        canReturnToAdmin = canReturnToAdmin,
        onDestinationSelected = viewModel::onDestinationSelected,
        onReportsSegmentSelected = viewModel::onReportsSegmentSelected,
        onOpenMyClaimsFromProfile = {
            viewModel.openReportsWithSegment(ReportsTabSegment.MY_CLAIMS)
        },
        onReportFabClick = viewModel::onOpenReportSheet,
        onReportTypeSelected = viewModel::onReportTypeSelected,
        onDismissReportSheet = viewModel::onDismissReportSheet,
        onReturnToAdminClick = onReturnToAdminClick,
        onSignOutClick = viewModel::onSignOutClicked,
        homeContent = {
            HomeTabRoute(
                refreshSignal = itemsRefreshSignal,
                onOpenExplore = onOpenExplore,
                onOpenItemDetail = onOpenItemDetail,
                onOpenMyReportsTab = {
                    viewModel.openReportsWithSegment(ReportsTabSegment.MY_REPORTS)
                },
                onOpenMyClaimsTab = {
                    viewModel.openReportsWithSegment(ReportsTabSegment.MY_CLAIMS)
                }
            )
        },
        reportsContent = {
            MyReportsTabRoute(
                refreshSignal = itemsRefreshSignal,
                onOpenItemDetail = onOpenItemDetail,
                onStartReportClick = viewModel::onOpenReportSheet
            )
        },
        claimsContent = {
            MyClaimsTabRoute(
                refreshSignal = itemsRefreshSignal,
                onOpenClaimDetail = onOpenClaimDetail,
                onBrowseFoundItemsClick = {
                    onOpenExplore(ItemType.FOUND, null, null)
                }
            )
        }
    )
}

@Composable
fun UserShellScreen(
    uiState: UserShellUiState,
    onDestinationSelected: (UserDestination) -> Unit,
    onReportFabClick: () -> Unit,
    onReportTypeSelected: (ReportIntentType) -> Unit,
    onDismissReportSheet: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
    canReturnToAdmin: Boolean = false,
    onReturnToAdminClick: () -> Unit = {},
    onReportsSegmentSelected: (ReportsTabSegment) -> Unit = {},
    onOpenMyClaimsFromProfile: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    homeContent: @Composable () -> Unit = {},
    reportsContent: @Composable () -> Unit = {},
    claimsContent: @Composable () -> Unit = {}
) {
    val current = uiState.selectedDestination

    BackHandler(enabled = current != UserDestination.HOME) {
        onDestinationSelected(UserDestination.HOME)
    }

    val leadingItems = UserDestination.leadingTabs.map { tab ->
        AppBottomNavItem(
            id = tab.routeKey,
            label = stringResource(tab.labelRes),
            icon = painterResource(tab.iconRes),
            isSelected = current == tab
        )
    }

    val trailingItems = UserDestination.trailingTabs.map { tab ->
        AppBottomNavItem(
            id = tab.routeKey,
            label = stringResource(tab.labelRes),
            icon = painterResource(tab.iconRes),
            isSelected = current == tab
        )
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (current == UserDestination.HOME) {
                val colorScheme = MaterialTheme.colorScheme
                val isDark = isSystemInDarkTheme()
                AppTopBar(
                    leadingContent = { AppBrandRow(markSize = 26.dp) },
                    actions = {
                        Surface(
                            modifier = Modifier.size(38.dp),
                            shape = CircleShape,
                            color = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surface,
                            border = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_bell),
                                    contentDescription = stringResource(R.string.cd_user_notifications),
                                    modifier = Modifier.size(19.dp),
                                    tint = colorScheme.onSurface
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 8.dp, end = 8.dp)
                                        .size(8.dp)
                                        .background(colorScheme.error, CircleShape)
                                )
                            }
                        }
                    }
                )
            } else {
                AppTopBar(
                    title = stringResource(current.topTitleRes),
                    subtitle = stringResource(current.topSubtitleRes)
                )
            }
        },
        bottomBar = {
            AppCenterFabBottomBar(
                leadingItems = leadingItems,
                trailingItems = trailingItems,
                fabIcon = painterResource(R.drawable.ic_plus),
                fabContentDescription = stringResource(R.string.cd_user_report_fab),
                onFabClick = onReportFabClick,
                onItemSelected = { key ->
                    UserDestination.fromRouteKey(key)?.let(onDestinationSelected)
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (current) {
                UserDestination.HOME -> homeContent()
                UserDestination.REPORTS -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        AppSegmentedToggle(
                            options = listOf(
                                AppSegmentOption(
                                    id = ReportsTabSegment.MY_REPORTS.name,
                                    label = stringResource(R.string.activity_segment_my_reports)
                                ),
                                AppSegmentOption(
                                    id = ReportsTabSegment.MY_CLAIMS.name,
                                    label = stringResource(R.string.activity_segment_my_claims)
                                )
                            ),
                            selectedId = uiState.selectedReportsSegment.name,
                            onOptionSelected = { id ->
                                ReportsTabSegment.entries
                                    .firstOrNull { it.name == id }
                                    ?.let(onReportsSegmentSelected)
                            },
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                        )

                        when (uiState.selectedReportsSegment) {
                            ReportsTabSegment.MY_REPORTS -> reportsContent()
                            ReportsTabSegment.MY_CLAIMS -> claimsContent()
                        }
                    }
                }
                UserDestination.PROFILE -> UserProfileShellContent(
                    uiState = uiState,
                    canReturnToAdmin = canReturnToAdmin,
                    onOpenMyClaimsClick = onOpenMyClaimsFromProfile,
                    onReturnToAdminClick = onReturnToAdminClick,
                    onSignOutClick = onSignOutClick
                )
                UserDestination.CHAT -> UserSectionPlaceholder(destination = current)
            }
        }
    }

    if (uiState.isReportSheetVisible) {
        ReportTypeBottomSheet(
            onSelectType = onReportTypeSelected,
            onDismiss = onDismissReportSheet
        )
    }
}

@Composable
private fun UserProfileShellContent(
    uiState: UserShellUiState,
    canReturnToAdmin: Boolean,
    onOpenMyClaimsClick: () -> Unit,
    onReturnToAdminClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val cardBorder = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = colorScheme.surface,
            border = cardBorder
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.userInitials,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colorScheme.onPrimaryContainer
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = uiState.userFullName.ifBlank { stringResource(R.string.app_name) },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (uiState.userEmail.isNotBlank()) {
                        Text(
                            text = uiState.userEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    AppStatusPill(
                        text = stringResource(
                            if (uiState.isAdmin) R.string.admin_badge_label else R.string.user_profile_verified_badge
                        )
                    )
                }
            }
        }

        if (!uiState.isAdmin) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(role = Role.Button, onClick = onOpenMyClaimsClick),
                shape = MaterialTheme.shapes.medium,
                color = colorScheme.surface,
                border = cardBorder
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_shield_check),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = colorScheme.onSecondaryContainer
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.profile_my_claims_title),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.profile_my_claims_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }

                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = colorScheme.primary
                    )
                }
            }
        }

        if (uiState.isAdmin && canReturnToAdmin) {
            AppButton(
                text = stringResource(R.string.home_return_to_admin),
                onClick = onReturnToAdminClick,
                modifier = Modifier.fillMaxWidth(),
                variant = AppButtonVariant.SECONDARY
            )
        }

        AppButton(
            text = stringResource(R.string.home_sign_out),
            onClick = onSignOutClick,
            modifier = Modifier.fillMaxWidth(),
            variant = AppButtonVariant.DESTRUCTIVE,
            leadingIcon = painterResource(R.drawable.ic_log_out)
        )
    }
}

@Composable
private fun UserSectionPlaceholder(destination: UserDestination) {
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
                text = stringResource(destination.topTitleRes),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.user_tab_placeholder_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(name = "UserShell — Light", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "UserShell — Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun UserShellScreenPreview() {
    BelongiTheme {
        UserShellScreen(
            uiState = UserShellUiState(
                userFirstName = "Sachin",
                userFullName = "Sachin Prabash",
                userEmail = "sachin@belongi.app",
                userInitials = "SP"
            ),
            onDestinationSelected = {},
            onReportFabClick = {},
            onReportTypeSelected = {},
            onDismissReportSheet = {},
            onSignOutClick = {},
            homeContent = {
                HomeTabContent(
                    uiState = HomeUiState(
                        isLoading = false,
                        stats = ItemStats(
                            openFoundCount = 24,
                            openLostCount = 18,
                            resolvedCount = 312
                        ),
                        categories = listOf(
                            CategoryNode(id = 1L, name = "Wallets"),
                            CategoryNode(id = 2L, name = "Phones")
                        )
                    ),
                    onSearchBarClick = {},
                    onLocationFilterClick = {},
                    onDismissLocationSheet = {},
                    onSelectCity = {},
                    onCategoryChipClick = {},
                    onSeeAllCategoriesClick = {},
                    onSeeAllFoundClick = {},
                    onSeeAllLostClick = {},
                    onOpenMyReportsClick = {},
                    onItemClick = {},
                    onRetryClick = {}
                )
            }
        )
    }
}
