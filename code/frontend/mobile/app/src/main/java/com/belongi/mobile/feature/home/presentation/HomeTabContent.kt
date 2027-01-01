package com.belongi.mobile.feature.home.presentation

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.belongi.mobile.feature.item.domain.model.ItemStats
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemSummary
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.presentation.rememberRelativeTimeLabel
import com.belongi.mobile.feature.item.presentation.toPillStyle
import com.belongi.mobile.ui.components.AppAlertBanner
import com.belongi.mobile.ui.components.AppBannerVariant
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
import com.belongi.mobile.ui.components.AppFilterChipItem
import com.belongi.mobile.ui.components.AppFilterChipRow
import com.belongi.mobile.ui.components.AppItemGridCard
import com.belongi.mobile.ui.components.AppItemRowCard
import com.belongi.mobile.ui.components.AppLocationFilterSheet
import com.belongi.mobile.ui.layout.LocalAppWindowSize
import com.belongi.mobile.ui.theme.BelongiTheme

@Composable
fun HomeTabRoute(
    @StringRes infoBannerRes: Int? = null,
    refreshSignal: Int = 0,
    onOpenExplore: (type: ItemType?, categoryId: Long?, city: String?) -> Unit,
    onOpenItemDetail: (Long) -> Unit,
    onOpenMyReportsTab: () -> Unit,
    onOpenMyClaimsTab: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(refreshSignal) {
        if (refreshSignal > 0) {
            viewModel.loadHomeFeed(isRefresh = true)
        }
    }

    HomeTabContent(
        uiState = uiState,
        infoBannerRes = infoBannerRes,
        onSearchBarClick = { onOpenExplore(null, null, uiState.selectedCity) },
        onLocationFilterClick = viewModel::onOpenLocationSheet,
        onDismissLocationSheet = viewModel::onDismissLocationSheet,
        onSelectCity = viewModel::onCitySelected,
        onCategoryChipClick = { categoryId ->
            onOpenExplore(null, categoryId, uiState.selectedCity)
        },
        onSeeAllCategoriesClick = { onOpenExplore(null, null, uiState.selectedCity) },
        onSeeAllFoundClick = { onOpenExplore(ItemType.FOUND, null, uiState.selectedCity) },
        onSeeAllLostClick = { onOpenExplore(ItemType.LOST, null, uiState.selectedCity) },
        onOpenMyReportsClick = onOpenMyReportsTab,
        onOpenMyClaimsClick = onOpenMyClaimsTab,
        onItemClick = onOpenItemDetail,
        onRetryClick = { viewModel.loadHomeFeed(isRefresh = false, forceRefreshCategories = true) }
    )
}

@Composable
fun HomeTabContent(
    uiState: HomeUiState,
    onSearchBarClick: () -> Unit,
    onLocationFilterClick: () -> Unit,
    onDismissLocationSheet: () -> Unit,
    onSelectCity: (String?) -> Unit,
    onCategoryChipClick: (Long?) -> Unit,
    onSeeAllCategoriesClick: () -> Unit,
    onSeeAllFoundClick: () -> Unit,
    onSeeAllLostClick: () -> Unit,
    onOpenMyReportsClick: () -> Unit,
    onItemClick: (Long) -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenMyClaimsClick: () -> Unit = {},
    @StringRes infoBannerRes: Int? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val cardBorder = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)
    val windowSize = LocalAppWindowSize.current
    val foundGridColumns = when {
        windowSize.isExpanded -> 4
        windowSize.isMedium -> 3
        else -> 2
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = if (windowSize.isTabletOrLarger) Alignment.TopCenter else Alignment.TopStart
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (windowSize.isExpanded) {
                    Modifier.widthIn(max = 1040.dp)
                } else if (windowSize.isMedium) {
                    Modifier.widthIn(max = 760.dp)
                } else {
                    Modifier
                }
            )
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (infoBannerRes != null) {
            AppAlertBanner(
                message = stringResource(infoBannerRes),
                variant = AppBannerVariant.INFO,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        // Unified Search + Embedded Location Filter Bar (matches belongi-ui.pen Aoya4 / dk00643)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(46.dp),
            shape = MaterialTheme.shapes.small,
            color = colorScheme.surface,
            border = cardBorder
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(role = Role.Button, onClick = onSearchBarClick)
                        .padding(start = 14.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = BelongiTheme.colors.textMuted
                    )
                    Text(
                        text = stringResource(R.string.user_home_search_placeholder),
                        style = MaterialTheme.typography.bodySmall,
                        color = BelongiTheme.colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(22.dp)
                        .background(
                            if (isDark) colorScheme.surfaceContainerHighest else colorScheme.outline
                        )
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxHeight()
                        .clickable(role = Role.Button, onClick = onLocationFilterClick)
                        .padding(horizontal = 12.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_map_pin),
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = colorScheme.primary
                    )
                    Text(
                        text = uiState.selectedCity ?: stringResource(R.string.location_filter_all),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colorScheme.onSurface,
                        maxLines = 1
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_down),
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 72.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = colorScheme.primary)
                }
            }

            uiState.loadErrorRes != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppAlertBanner(
                        message = stringResource(uiState.loadErrorRes),
                        variant = AppBannerVariant.ERROR
                    )
                    AppButton(
                        text = stringResource(R.string.admin_category_retry),
                        onClick = onRetryClick,
                        variant = AppButtonVariant.SECONDARY,
                        leadingIcon = painterResource(R.drawable.ic_refresh_cw)
                    )
                }
            }

            else -> {
                // Browse by Category Section
                if (uiState.categories.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HomeSectionHeader(
                            title = stringResource(R.string.home_browse_categories_title),
                            actionLabel = stringResource(R.string.home_action_see_all),
                            onActionClick = onSeeAllCategoriesClick,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )

                        val chips = buildList {
                            add(
                                AppFilterChipItem(
                                    id = CHIP_ALL_ID,
                                    label = stringResource(R.string.home_chip_all_categories),
                                    isSelected = true
                                )
                            )
                            uiState.categories.forEach { cat ->
                                add(
                                    AppFilterChipItem(
                                        id = cat.id.toString(),
                                        label = cat.name,
                                        isSelected = false
                                    )
                                )
                            }
                        }

                        AppFilterChipRow(
                            chips = chips,
                            onChipSelected = { chipId ->
                                if (chipId == CHIP_ALL_ID) {
                                    onCategoryChipClick(null)
                                } else {
                                    chipId.toLongOrNull()?.let(onCategoryChipClick)
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 20.dp)
                        )
                    }
                }

                // Live 3-Column Community Activity Strip
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(66.dp),
                    shape = MaterialTheme.shapes.medium,
                    color = colorScheme.surface,
                    border = cardBorder
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HomeCommunityStatCell(
                            value = uiState.stats.openFoundCount.toString(),
                            label = stringResource(R.string.user_home_stat_found),
                            valueColor = if (isDark) {
                                colorScheme.secondary
                            } else {
                                colorScheme.onSecondaryContainer
                            },
                            modifier = Modifier.weight(1f)
                        )
                        HomeStatDivider(isDark = isDark)
                        HomeCommunityStatCell(
                            value = uiState.stats.openLostCount.toString(),
                            label = stringResource(R.string.user_home_stat_lost),
                            valueColor = colorScheme.error,
                            modifier = Modifier.weight(1f)
                        )
                        HomeStatDivider(isDark = isDark)
                        HomeCommunityStatCell(
                            value = uiState.stats.resolvedCount.toString(),
                            label = stringResource(R.string.user_home_stat_returned),
                            valueColor = colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Active Ownership Claims Card (shown when standard user has pending or approved claims)
                val activeClaimsTotal = uiState.myPendingClaimsCount + uiState.myApprovedClaimsCount
                if (!uiState.isAdmin && activeClaimsTotal > 0L) {
                    val hasApproved = uiState.myApprovedClaimsCount > 0L
                    val titleText = if (hasApproved) {
                        val cnt = uiState.myApprovedClaimsCount.toInt()
                        if (cnt == 1) {
                            stringResource(R.string.home_active_claims_pickup_ready_title, cnt)
                        } else {
                            stringResource(R.string.home_active_claims_pickup_ready_plural, cnt)
                        }
                    } else {
                        val cnt = uiState.myPendingClaimsCount.toInt()
                        if (cnt == 1) {
                            stringResource(R.string.home_active_claims_pending_title, cnt)
                        } else {
                            stringResource(R.string.home_active_claims_pending_plural, cnt)
                        }
                    }
                    val subText = stringResource(
                        if (hasApproved) {
                            R.string.home_active_claims_pickup_ready_sub
                        } else {
                            R.string.home_active_claims_pending_sub
                        }
                    )

                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeSectionHeader(
                            title = stringResource(R.string.home_active_claims_title),
                            actionLabel = stringResource(R.string.home_active_claims_action),
                            onActionClick = onOpenMyClaimsClick
                        )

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
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (hasApproved) {
                                                colorScheme.secondaryContainer
                                            } else {
                                                colorScheme.primaryContainer
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(
                                            if (hasApproved) R.drawable.ic_key_round else R.drawable.ic_shield_check
                                        ),
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                        tint = if (hasApproved) {
                                            colorScheme.onSecondaryContainer
                                        } else {
                                            colorScheme.onPrimaryContainer
                                        }
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = titleText,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = colorScheme.onSurface
                                    )
                                    Text(
                                        text = subText,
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
                }

                // Recently Found (2-column grid matching belongi-ui.pen)
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeSectionHeader(
                        title = stringResource(R.string.home_recently_found_title),
                        actionLabel = stringResource(R.string.home_action_see_all),
                        onActionClick = onSeeAllFoundClick
                    )

                    if (uiState.recentFound.isEmpty()) {
                        HomeInlineEmptyCard(
                            message = stringResource(R.string.home_empty_found_message),
                            border = cardBorder
                        )
                    } else {
                        uiState.recentFound.chunked(foundGridColumns).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { item ->
                                    val pill = item.itemType.toPillStyle()
                                    val relTime = rememberRelativeTimeLabel(
                                        createdAtIso = item.createdAt,
                                        fallbackEventDate = item.eventDate
                                    )
                                    AppItemGridCard(
                                        title = item.title,
                                        locationLabel = item.city,
                                        timeLabel = relTime,
                                        badgeText = pill.label,
                                        badgeContainerColor = pill.containerColor,
                                        badgeContentColor = pill.contentColor,
                                        thumbnailModel = item.thumbnailUrl,
                                        imageCount = item.imageCount,
                                        onClick = { onItemClick(item.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(foundGridColumns - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Recently Lost (compact rows matching belongi-ui.pen)
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeSectionHeader(
                        title = stringResource(R.string.home_recently_lost_title),
                        actionLabel = stringResource(R.string.home_action_see_all),
                        onActionClick = onSeeAllLostClick
                    )

                    if (uiState.recentLost.isEmpty()) {
                        HomeInlineEmptyCard(
                            message = stringResource(R.string.home_empty_lost_message),
                            border = cardBorder
                        )
                    } else {
                        uiState.recentLost.forEach { item ->
                            val pill = item.itemType.toPillStyle()
                            val relTime = rememberRelativeTimeLabel(
                                createdAtIso = item.createdAt,
                                fallbackEventDate = item.eventDate
                            )
                            AppItemRowCard(
                                title = item.title,
                                subtitle = "${item.locationName} · $relTime",
                                badgeText = pill.label,
                                badgeContainerColor = pill.containerColor,
                                badgeContentColor = pill.contentColor,
                                thumbnailModel = item.thumbnailUrl,
                                onClick = { onItemClick(item.id) }
                            )
                        }
                    }
                }

                // Your Reports Preview (shown when standard user has at least 1 report)
                val myLatest = uiState.latestMyReport
                if (!uiState.isAdmin && myLatest != null) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeSectionHeader(
                            title = stringResource(R.string.home_your_reports_title),
                            actionLabel = stringResource(R.string.home_action_my_reports),
                            onActionClick = onOpenMyReportsClick
                        )

                        val statusPill = myLatest.status.toPillStyle()
                        val typePrefix = stringResource(
                            if (myLatest.itemType == ItemType.LOST) {
                                R.string.item_detail_event_lost_prefix
                            } else {
                                R.string.item_detail_event_found_prefix
                            }
                        )
                        val relTime = rememberRelativeTimeLabel(
                            createdAtIso = myLatest.createdAt,
                            fallbackEventDate = myLatest.eventDate
                        )

                        AppItemRowCard(
                            title = myLatest.title,
                            subtitle = stringResource(
                                R.string.home_row_meta_format,
                                typePrefix,
                                myLatest.city,
                                relTime
                            ),
                            badgeText = statusPill.label,
                            badgeContainerColor = statusPill.containerColor,
                            badgeContentColor = statusPill.contentColor,
                            thumbnailModel = myLatest.thumbnailUrl,
                            showChevron = true,
                            onClick = { onItemClick(myLatest.id) }
                        )
                    }
                }
            }
        }
    }
    }

    if (uiState.isLocationSheetOpen) {
        AppLocationFilterSheet(
            selectedCity = uiState.selectedCity,
            onSelectCity = onSelectCity,
            onDismiss = onDismissLocationSheet
        )
    }
}

@Composable
private fun HomeSectionHeader(
    title: String,
    actionLabel: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clip(MaterialTheme.shapes.small)
                .clickable(role = Role.Button, onClick = onActionClick)
                .padding(horizontal = 6.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun HomeCommunityStatCell(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun HomeStatDivider(isDark: Boolean) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(30.dp)
            .background(if (isDark) colorScheme.surfaceContainerHighest else colorScheme.outline)
    )
}

@Composable
private fun HomeInlineEmptyCard(
    message: String,
    border: BorderStroke?
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = border
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
        )
    }
}

private const val CHIP_ALL_ID = "all"

@Preview(name = "HomeTabContent — Light", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "HomeTabContent — Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
internal fun HomeTabContentPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            HomeTabContent(
                uiState = HomeUiState(
                    isLoading = false,
                    selectedCity = "Colombo 07",
                    stats = ItemStats(openFoundCount = 24, openLostCount = 18, resolvedCount = 312),
                    categories = listOf(
                        CategoryNode(id = 1L, name = "Wallets"),
                        CategoryNode(id = 2L, name = "Electronics"),
                        CategoryNode(id = 3L, name = "Keys"),
                        CategoryNode(id = 4L, name = "Bags")
                    ),
                    recentFound = listOf(
                        ItemSummary(
                            id = 1L,
                            title = "Black leather wallet",
                            itemType = ItemType.FOUND,
                            status = ItemStatus.OPEN,
                            categoryId = 1L,
                            categoryName = "Wallets",
                            locationName = "City Park",
                            city = "Colombo 07",
                            eventDate = "2026-12-30",
                            imageCount = 2
                        ),
                        ItemSummary(
                            id = 2L,
                            title = "Silver key set",
                            itemType = ItemType.FOUND,
                            status = ItemStatus.OPEN,
                            categoryId = 3L,
                            categoryName = "Keys",
                            locationName = "Galle Face",
                            city = "Colombo 03",
                            eventDate = "2026-12-30"
                        )
                    ),
                    recentLost = listOf(
                        ItemSummary(
                            id = 3L,
                            title = "Blue canvas backpack",
                            itemType = ItemType.LOST,
                            status = ItemStatus.OPEN,
                            categoryId = 4L,
                            categoryName = "Bags",
                            locationName = "Univ. of Colombo",
                            city = "Colombo 07",
                            eventDate = "2026-12-29"
                        )
                    ),
                    latestMyReport = ItemSummary(
                        id = 1L,
                        title = "Black leather wallet",
                        itemType = ItemType.LOST,
                        status = ItemStatus.OPEN,
                        categoryId = 1L,
                        categoryName = "Wallets",
                        locationName = "Main Library",
                        city = "Colombo 07",
                        eventDate = "2026-12-30"
                    ),
                    myTotalReportsCount = 1L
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
    }
}
