package com.belongi.mobile.feature.user.presentation.shell

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.belongi.mobile.R
import com.belongi.mobile.feature.user.presentation.navigation.UserDestination
import com.belongi.mobile.ui.components.AppAlertBanner
import com.belongi.mobile.ui.components.AppBannerVariant
import com.belongi.mobile.ui.components.AppBottomNavItem
import com.belongi.mobile.ui.components.AppBrandRow
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
import com.belongi.mobile.ui.components.AppCenterFabBottomBar
import com.belongi.mobile.ui.components.AppStatusPill
import com.belongi.mobile.ui.components.AppWorkspaceTopBar
import com.belongi.mobile.ui.theme.BelongiTheme

@Composable
fun UserShellRoute(
    canReturnToAdmin: Boolean = false,
    onReturnToAdminClick: () -> Unit = {},
    onStartReport: (ReportIntentType) -> Unit = {},
    onSignedOut: () -> Unit,
    viewModel: UserShellViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                UserShellEvent.SignedOut -> onSignedOut()
                is UserShellEvent.StartReport -> onStartReport(event.type)
            }
        }
    }

    UserShellScreen(
        uiState = uiState,
        canReturnToAdmin = canReturnToAdmin,
        onDestinationSelected = viewModel::onDestinationSelected,
        onReportFabClick = viewModel::onOpenReportSheet,
        onReportTypeSelected = viewModel::onReportTypeSelected,
        onDismissReportSheet = viewModel::onDismissReportSheet,
        onReturnToAdminClick = onReturnToAdminClick,
        onSignOutClick = viewModel::onSignOutClicked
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
    onReturnToAdminClick: () -> Unit = {}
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
        topBar = {
            if (current == UserDestination.HOME) {
                UserHomeTopHeader(firstName = uiState.userFirstName)
            } else {
                AppWorkspaceTopBar(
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
                UserDestination.HOME -> UserHomeShellContent(
                    infoBannerRes = uiState.infoBannerRes,
                    onLostQuickClick = { onReportTypeSelected(ReportIntentType.LOST) },
                    onFoundQuickClick = { onReportTypeSelected(ReportIntentType.FOUND) }
                )

                UserDestination.PROFILE -> UserProfileShellContent(
                    uiState = uiState,
                    canReturnToAdmin = canReturnToAdmin,
                    onReturnToAdminClick = onReturnToAdminClick,
                    onSignOutClick = onSignOutClick
                )

                else -> UserSectionPlaceholder(destination = current)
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
private fun UserHomeTopHeader(firstName: String) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val bellContainer = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surface
    val bellBorder = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorScheme.background)
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppBrandRow(markSize = 26.dp)

            Surface(
                modifier = Modifier.size(38.dp),
                shape = CircleShape,
                color = bellContainer,
                border = bellBorder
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

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = if (firstName.isNotBlank()) {
                    stringResource(R.string.user_home_greeting, firstName)
                } else {
                    stringResource(R.string.user_home_greeting_default)
                },
                style = MaterialTheme.typography.headlineMedium,
                color = colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.user_home_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun UserHomeShellContent(
    infoBannerRes: Int?,
    onLostQuickClick: () -> Unit,
    onFoundQuickClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val extended = BelongiTheme.colors
    val isDark = isSystemInDarkTheme()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (infoBannerRes != null) {
            AppAlertBanner(
                message = stringResource(infoBannerRes),
                variant = AppBannerVariant.INFO
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickReportActionCard(
                title = stringResource(R.string.user_quick_lost_title),
                subtitle = stringResource(R.string.user_quick_lost_subtitle),
                icon = painterResource(R.drawable.ic_search_x),
                cardColor = extended.lostQuickCard,
                borderColor = if (isDark) null else extended.lostQuickBorder,
                iconBgColor = extended.lostQuickIconBg,
                iconTint = colorScheme.error,
                textColor = extended.onLostQuickCard,
                onClick = onLostQuickClick,
                modifier = Modifier.weight(1f)
            )
            QuickReportActionCard(
                title = stringResource(R.string.user_quick_found_title),
                subtitle = stringResource(R.string.user_quick_found_subtitle),
                icon = painterResource(R.drawable.ic_package_check),
                cardColor = extended.foundQuickCard,
                borderColor = if (isDark) null else extended.foundQuickBorder,
                iconBgColor = extended.foundQuickIconBg,
                iconTint = if (isDark) colorScheme.secondary else colorScheme.onSecondaryContainer,
                textColor = extended.onFoundQuickCard,
                onClick = onFoundQuickClick,
                modifier = Modifier.weight(1f)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 36.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.user_tab_placeholder_message),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun QuickReportActionCard(
    title: String,
    subtitle: String,
    icon: Painter,
    cardColor: Color,
    borderColor: Color?,
    iconBgColor: Color,
    iconTint: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = cardColor,
        border = borderColor?.let { BorderStroke(1.dp, it) }
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp),
                    tint = iconTint
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun UserProfileShellContent(
    uiState: UserShellUiState,
    canReturnToAdmin: Boolean,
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
            onSignOutClick = {}
        )
    }
}
