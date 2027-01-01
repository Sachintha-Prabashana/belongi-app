package com.belongi.mobile.feature.item.presentation.myreports

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.belongi.mobile.R
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemSummary
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.presentation.rememberRelativeTimeLabel
import com.belongi.mobile.feature.item.presentation.toPillStyle
import com.belongi.mobile.ui.components.AppAlertBanner
import com.belongi.mobile.ui.components.AppBannerVariant
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
import com.belongi.mobile.ui.components.AppEmptyState
import com.belongi.mobile.ui.components.AppFilterChipItem
import com.belongi.mobile.ui.components.AppFilterChipRow
import com.belongi.mobile.ui.components.AppItemRowCard
import com.belongi.mobile.ui.layout.LocalAppWindowSize
import com.belongi.mobile.ui.theme.BelongiTheme

@Composable
fun MyReportsTabRoute(
    refreshSignal: Int = 0,
    onOpenItemDetail: (Long) -> Unit,
    onStartReportClick: () -> Unit,
    viewModel: MyReportsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(refreshSignal) {
        if (refreshSignal > 0) {
            viewModel.loadFirstPage(scrollToTop = false)
        }
    }

    MyReportsTabContent(
        uiState = uiState,
        onFilterSelected = viewModel::onFilterSelected,
        onItemClick = onOpenItemDetail,
        onStartReportClick = onStartReportClick,
        onLoadMore = viewModel::loadNextPage,
        onRetryClick = { viewModel.loadFirstPage(scrollToTop = false) }
    )
}

@Composable
fun MyReportsTabContent(
    uiState: MyReportsUiState,
    onFilterSelected: (MyReportsFilter) -> Unit,
    onItemClick: (Long) -> Unit,
    onStartReportClick: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val border = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)
    val listState = rememberLazyListState()
    val windowSize = LocalAppWindowSize.current
    val columns = if (windowSize.isTabletOrLarger) 2 else 1

    val shouldLoadMore by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 0 && lastVisibleIndex >= totalItems - 2
        }
    }

    LaunchedEffect(
        shouldLoadMore,
        uiState.hasNextPage,
        uiState.isLoading,
        uiState.isLoadingMore,
        uiState.loadMoreErrorRes
    ) {
        if (
            shouldLoadMore &&
            uiState.hasNextPage &&
            !uiState.isLoading &&
            !uiState.isLoadingMore &&
            uiState.loadMoreErrorRes == null
        ) {
            onLoadMore()
        }
    }

    LaunchedEffect(uiState.scrollToTopSignal) {
        if (uiState.scrollToTopSignal > 0) {
            listState.animateScrollToItem(0)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 3-Column Stats Strip (Active, Closed, Recovered — matches updated nyooO / p1Nnqm)
        item(key = "my_reports_stats") {
            val isZero = uiState.totalCount == 0L
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MyReportsStatTile(
                    value = uiState.openCount.toString(),
                    label = stringResource(R.string.my_reports_stat_active),
                    containerColor = if (isZero) {
                        colorScheme.surfaceVariant
                    } else {
                        colorScheme.primaryContainer
                    },
                    contentColor = if (isZero) {
                        colorScheme.onSurfaceVariant
                    } else {
                        colorScheme.onPrimaryContainer
                    },
                    modifier = Modifier.weight(1f)
                )
                MyReportsStatTile(
                    value = uiState.closedCount.toString(),
                    label = stringResource(R.string.my_reports_stat_closed),
                    containerColor = colorScheme.surfaceVariant,
                    contentColor = colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                MyReportsStatTile(
                    value = uiState.resolvedCount.toString(),
                    label = stringResource(R.string.my_reports_stat_recovered),
                    containerColor = if (isZero) {
                        colorScheme.surfaceVariant
                    } else {
                        colorScheme.secondaryContainer
                    },
                    contentColor = if (isZero) {
                        colorScheme.onSurfaceVariant
                    } else {
                        colorScheme.onSecondaryContainer
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Filter Chips
        item(key = "my_reports_filters") {
            val filterChips = listOf(
                AppFilterChipItem(
                    id = MyReportsFilter.ALL.name,
                    label = stringResource(R.string.my_reports_filter_all),
                    isSelected = uiState.selectedFilter == MyReportsFilter.ALL
                ),
                AppFilterChipItem(
                    id = MyReportsFilter.LOST.name,
                    label = stringResource(R.string.my_reports_filter_lost),
                    isSelected = uiState.selectedFilter == MyReportsFilter.LOST
                ),
                AppFilterChipItem(
                    id = MyReportsFilter.FOUND.name,
                    label = stringResource(R.string.my_reports_filter_found),
                    isSelected = uiState.selectedFilter == MyReportsFilter.FOUND
                ),
                AppFilterChipItem(
                    id = MyReportsFilter.OPEN.name,
                    label = stringResource(R.string.my_reports_filter_open),
                    isSelected = uiState.selectedFilter == MyReportsFilter.OPEN
                ),
                AppFilterChipItem(
                    id = MyReportsFilter.CLOSED.name,
                    label = stringResource(R.string.my_reports_filter_closed),
                    isSelected = uiState.selectedFilter == MyReportsFilter.CLOSED
                ),
                AppFilterChipItem(
                    id = MyReportsFilter.RESOLVED.name,
                    label = stringResource(R.string.my_reports_filter_resolved),
                    isSelected = uiState.selectedFilter == MyReportsFilter.RESOLVED
                )
            )

            AppFilterChipRow(
                chips = filterChips,
                onChipSelected = { id ->
                    MyReportsFilter.entries.firstOrNull { it.name == id }?.let(onFilterSelected)
                },
                contentPadding = PaddingValues(horizontal = 20.dp)
            )
        }

        when {
            uiState.isLoading -> {
                item(key = "my_reports_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 72.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = colorScheme.primary)
                    }
                }
            }

            uiState.loadErrorRes != null -> {
                item(key = "my_reports_error") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 48.dp),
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
            }

            uiState.items.isEmpty() -> {
                val hasNoReportsAtAll = uiState.totalCount == 0L &&
                    uiState.selectedFilter == MyReportsFilter.ALL

                item(key = "my_reports_empty") {
                    if (hasNoReportsAtAll) {
                        AppEmptyState(
                            icon = painterResource(R.drawable.ic_clipboard_list),
                            title = stringResource(R.string.my_reports_empty_title),
                            subtitle = stringResource(R.string.my_reports_empty_subtitle),
                            primaryActionLabel = stringResource(R.string.my_reports_empty_cta),
                            primaryActionIcon = painterResource(R.drawable.ic_plus),
                            onPrimaryActionClick = onStartReportClick
                        )
                    } else {
                        AppEmptyState(
                            icon = painterResource(R.drawable.ic_clipboard_list),
                            title = stringResource(R.string.my_reports_filter_empty_title),
                            subtitle = stringResource(R.string.my_reports_filter_empty_subtitle),
                            secondaryActionLabel = if (uiState.selectedFilter != MyReportsFilter.ALL) {
                                stringResource(R.string.my_reports_show_all_cta)
                            } else {
                                null
                            },
                            onSecondaryActionClick = if (uiState.selectedFilter != MyReportsFilter.ALL) {
                                { onFilterSelected(MyReportsFilter.ALL) }
                            } else {
                                null
                            }
                        )
                    }
                }

                if (hasNoReportsAtAll) {
                    item(key = "my_reports_info_card") {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            shape = MaterialTheme.shapes.medium,
                            color = colorScheme.surface,
                            border = border
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_info),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = colorScheme.primary
                                )
                                Text(
                                    text = stringResource(R.string.my_reports_info_note),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                val rows = uiState.items.chunked(columns)
                items(
                    items = rows,
                    key = { row -> "my_report_row_${row.first().id}" }
                ) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            val statusPill = item.status.toPillStyle()
                            val typePrefix = stringResource(
                                if (item.itemType == ItemType.LOST) {
                                    R.string.item_detail_event_lost_prefix
                                } else {
                                    R.string.item_detail_event_found_prefix
                                }
                            )
                            val relTime = rememberRelativeTimeLabel(
                                createdAtIso = item.createdAt,
                                fallbackEventDate = item.eventDate
                            )

                            AppItemRowCard(
                                title = item.title,
                                subtitle = stringResource(
                                    R.string.home_row_meta_format,
                                    typePrefix,
                                    item.city,
                                    relTime
                                ),
                                badgeText = statusPill.label,
                                badgeContainerColor = statusPill.containerColor,
                                badgeContentColor = statusPill.contentColor,
                                thumbnailModel = item.thumbnailUrl,
                                showChevron = true,
                                onClick = { onItemClick(item.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        if (uiState.isLoadingMore) {
            item(key = "my_reports_load_more_spinner") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = colorScheme.primary,
                        strokeWidth = 2.dp
                    )
                }
            }
        } else if (uiState.loadMoreErrorRes != null) {
            item(key = "my_reports_load_more_error") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.explore_load_more_error),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.error
                    )
                    AppButton(
                        text = stringResource(R.string.admin_category_load_more_retry),
                        onClick = onLoadMore,
                        variant = AppButtonVariant.SECONDARY
                    )
                }
            }
        }
    }
}

@Composable
private fun MyReportsStatTile(
    value: String,
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Preview(name = "MyReports Populated — Light", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "MyReports Empty — Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun MyReportsTabContentPreview() {
    BelongiTheme {
        val isDark = isSystemInDarkTheme()
        Surface(color = MaterialTheme.colorScheme.background) {
            MyReportsTabContent(
                uiState = if (isDark) {
                    MyReportsUiState(isLoading = false, totalCount = 0L)
                } else {
                    MyReportsUiState(
                        isLoading = false,
                        totalCount = 3L,
                        openCount = 1L,
                        closedCount = 1L,
                        resolvedCount = 1L,
                        items = listOf(
                            ItemSummary(
                                id = 1L,
                                title = "Black leather wallet",
                                itemType = ItemType.LOST,
                                status = ItemStatus.OPEN,
                                categoryId = 1L,
                                categoryName = "Wallets",
                                locationName = "City Park",
                                city = "Colombo 07",
                                eventDate = "2026-12-30"
                            ),
                            ItemSummary(
                                id = 2L,
                                title = "Silver key set",
                                itemType = ItemType.FOUND,
                                status = ItemStatus.RESOLVED,
                                categoryId = 2L,
                                categoryName = "Keys",
                                locationName = "Galle Face",
                                city = "Colombo 03",
                                eventDate = "2026-12-25"
                            ),
                            ItemSummary(
                                id = 3L,
                                title = "Black smartphone",
                                itemType = ItemType.FOUND,
                                status = ItemStatus.CLOSED,
                                categoryId = 3L,
                                categoryName = "Phones",
                                locationName = "Bus Stand",
                                city = "Nugegoda",
                                eventDate = "2026-12-20"
                            )
                        )
                    )
                },
                onFilterSelected = {},
                onItemClick = {},
                onStartReportClick = {},
                onLoadMore = {},
                onRetryClick = {}
            )
        }
    }
}
