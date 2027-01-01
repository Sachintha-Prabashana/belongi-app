package com.belongi.mobile.feature.admin.item.presentation

import android.content.res.Configuration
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.belongi.mobile.feature.item.presentation.detail.ItemDetailRoute
import com.belongi.mobile.ui.components.AppAlertBanner
import com.belongi.mobile.ui.components.AppBannerVariant
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
import com.belongi.mobile.ui.components.AppEmptyState
import com.belongi.mobile.ui.components.AppFilterChipItem
import com.belongi.mobile.ui.components.AppFilterChipRow
import com.belongi.mobile.ui.components.AppSearchField
import com.belongi.mobile.ui.layout.AppDetailEmptyPane
import com.belongi.mobile.ui.layout.AppSplitPane
import com.belongi.mobile.ui.layout.LocalAppWindowSize
import com.belongi.mobile.ui.theme.BelongiTheme

@Composable
fun AdminItemsRoute(
    refreshSignal: Int = 0,
    onItemClick: (Long) -> Unit,
    viewModel: AdminItemsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val windowSize = LocalAppWindowSize.current
    var selectedItemId by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(refreshSignal) {
        if (refreshSignal > 0) {
            viewModel.loadItems(isRefresh = true, scrollToTop = true)
        }
    }

    LaunchedEffect(windowSize.isExpanded, uiState.items) {
        if (windowSize.isExpanded && selectedItemId == null && uiState.items.isNotEmpty()) {
            selectedItemId = uiState.items.first().id
        }
    }

    val detailPaneContent: @Composable () -> Unit = {
        val activeId = selectedItemId
        if (activeId != null) {
            ItemDetailRoute(
                itemId = activeId,
                showBackButton = false,
                onBackClick = { selectedItemId = null },
                onEditClick = { onItemClick(it) },
                onItemDeleted = {
                    selectedItemId = null
                    viewModel.loadItems(isRefresh = true, scrollToTop = false)
                }
            )
        } else {
            AppDetailEmptyPane(
                icon = painterResource(R.drawable.ic_package_search),
                title = stringResource(R.string.admin_items_detail_empty_title),
                subtitle = stringResource(R.string.admin_items_detail_empty_subtitle)
            )
        }
    }

    AdminItemsScreen(
        uiState = uiState,
        onSearchQueryChange = viewModel::onSearchQueryChanged,
        onFilterSelected = viewModel::onFilterSelected,
        onClearFiltersClick = viewModel::onClearFilters,
        onLoadMore = viewModel::loadNextPage,
        onRetryClick = { viewModel.loadItems(isRefresh = false) },
        onItemClick = { clickedId ->
            if (windowSize.isExpanded) {
                selectedItemId = clickedId
            } else {
                onItemClick(clickedId)
            }
        },
        onCloseItemClick = { id -> viewModel.onModerateStatus(id, ItemStatus.CLOSED) },
        onReopenOrRestoreClick = { id -> viewModel.onModerateStatus(id, ItemStatus.OPEN) },
        onRequestRemoveClick = viewModel::onRequestRemove,
        onDismissRemoveDialog = viewModel::onDismissRemoveDialog,
        onConfirmRemoveClick = viewModel::onConfirmRemove,
        detailPane = if (windowSize.isExpanded) detailPaneContent else null
    )
}

@Composable
fun AdminItemsScreen(
    uiState: AdminItemsUiState,
    onSearchQueryChange: (String) -> Unit,
    onFilterSelected: (AdminItemsFilter) -> Unit,
    onClearFiltersClick: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryClick: () -> Unit,
    onItemClick: (Long) -> Unit,
    onCloseItemClick: (Long) -> Unit,
    onReopenOrRestoreClick: (Long) -> Unit,
    onRequestRemoveClick: (ItemSummary) -> Unit,
    onDismissRemoveDialog: () -> Unit,
    onConfirmRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
    detailPane: (@Composable () -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    val windowSize = LocalAppWindowSize.current
    val columns = if (windowSize.isMedium && detailPane == null) 2 else 1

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
        uiState.isRefreshing,
        uiState.isLoadingMore,
        uiState.loadMoreErrorRes
    ) {
        if (
            shouldLoadMore &&
            uiState.hasNextPage &&
            !uiState.isLoading &&
            !uiState.isRefreshing &&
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

    val listContent: @Composable () -> Unit = {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        item(key = "admin_items_search") {
            AppSearchField(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = stringResource(R.string.admin_items_search_placeholder),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        item(key = "admin_items_filters") {
            val filterChips = listOf(
                AppFilterChipItem(
                    id = AdminItemsFilter.ALL.name,
                    label = stringResource(R.string.admin_items_filter_all),
                    isSelected = uiState.selectedFilter == AdminItemsFilter.ALL
                ),
                AppFilterChipItem(
                    id = AdminItemsFilter.LOST.name,
                    label = stringResource(R.string.admin_items_filter_lost),
                    isSelected = uiState.selectedFilter == AdminItemsFilter.LOST
                ),
                AppFilterChipItem(
                    id = AdminItemsFilter.FOUND.name,
                    label = stringResource(R.string.admin_items_filter_found),
                    isSelected = uiState.selectedFilter == AdminItemsFilter.FOUND
                ),
                AppFilterChipItem(
                    id = AdminItemsFilter.OPEN.name,
                    label = stringResource(R.string.admin_items_filter_open),
                    isSelected = uiState.selectedFilter == AdminItemsFilter.OPEN
                ),
                AppFilterChipItem(
                    id = AdminItemsFilter.CLOSED.name,
                    label = stringResource(R.string.admin_items_filter_closed),
                    isSelected = uiState.selectedFilter == AdminItemsFilter.CLOSED
                ),
                AppFilterChipItem(
                    id = AdminItemsFilter.RESOLVED.name,
                    label = stringResource(R.string.admin_items_filter_resolved),
                    isSelected = uiState.selectedFilter == AdminItemsFilter.RESOLVED
                ),
                AppFilterChipItem(
                    id = AdminItemsFilter.REMOVED.name,
                    label = stringResource(R.string.admin_items_filter_removed),
                    isSelected = uiState.selectedFilter == AdminItemsFilter.REMOVED
                )
            )

            AppFilterChipRow(
                chips = filterChips,
                onChipSelected = { id ->
                    AdminItemsFilter.entries.firstOrNull { it.name == id }?.let(onFilterSelected)
                },
                contentPadding = PaddingValues(horizontal = 20.dp)
            )
        }

        if (uiState.banner != null) {
            item(key = "admin_items_banner") {
                AppAlertBanner(
                    message = stringResource(uiState.banner.messageRes),
                    variant = uiState.banner.variant,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }

        when {
            uiState.isLoading -> {
                item(key = "admin_items_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = colorScheme.primary)
                    }
                }
            }

            uiState.loadErrorRes != null -> {
                item(key = "admin_items_error") {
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
                item(key = "admin_items_empty") {
                    AppEmptyState(
                        icon = painterResource(R.drawable.ic_package_search),
                        title = stringResource(R.string.admin_items_empty_title),
                        subtitle = stringResource(
                            if (uiState.hasActiveFilters) {
                                R.string.admin_items_empty_filtered_subtitle
                            } else {
                                R.string.admin_items_empty_unfiltered_subtitle
                            }
                        ),
                        secondaryActionLabel = if (uiState.hasActiveFilters) {
                            stringResource(R.string.admin_items_clear_filters)
                        } else {
                            null
                        },
                        onSecondaryActionClick = if (uiState.hasActiveFilters) {
                            onClearFiltersClick
                        } else {
                            null
                        }
                    )
                }
            }

            else -> {
                val rows = uiState.items.chunked(columns)
                items(
                    items = rows,
                    key = { row -> "admin_item_row_${row.first().id}" }
                ) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        rowItems.forEach { item ->
                            AdminItemModerationCard(
                                item = item,
                                isMutating = uiState.mutatingItemId == item.id,
                                onCardClick = { onItemClick(item.id) },
                                onCloseClick = { onCloseItemClick(item.id) },
                                onReopenOrRestoreClick = { onReopenOrRestoreClick(item.id) },
                                onRemoveClick = { onRequestRemoveClick(item) },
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
            item(key = "admin_items_load_more_spinner") {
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
            item(key = "admin_items_load_more_error") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.admin_items_load_more_error),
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

    if (detailPane != null) {
        AppSplitPane(
            listPaneWidth = 410.dp,
            listPane = listContent,
            detailPane = detailPane,
            modifier = modifier
        )
    } else {
        Box(modifier = modifier.fillMaxSize()) {
            listContent()
        }
    }

    val pendingRemove = uiState.pendingRemoveItem
    if (pendingRemove != null) {
        AlertDialog(
            onDismissRequest = onDismissRemoveDialog,
            title = {
                Text(
                    text = stringResource(R.string.admin_items_remove_dialog_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.admin_items_remove_dialog_body, pendingRemove.title),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirmRemoveClick,
                    enabled = uiState.mutatingItemId == null
                ) {
                    Text(
                        text = stringResource(R.string.admin_items_remove_confirm),
                        color = colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissRemoveDialog,
                    enabled = uiState.mutatingItemId == null
                ) {
                    Text(text = stringResource(R.string.admin_items_remove_cancel))
                }
            }
        )
    }
}

@Preview(name = "AdminItems — Light", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "AdminItems — Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AdminItemsScreenPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            AdminItemsScreen(
                uiState = AdminItemsUiState(
                    isLoading = false,
                    items = listOf(
                        ItemSummary(
                            id = 1L,
                            title = "iPhone 15 Pro Max",
                            itemType = ItemType.FOUND,
                            status = ItemStatus.OPEN,
                            categoryId = 2L,
                            categoryName = "Electronics",
                            locationName = "Colombo 03",
                            city = "Colombo 03",
                            eventDate = "2026-12-30"
                        ),
                        ItemSummary(
                            id = 2L,
                            title = "Crypto Giveaway Flyer",
                            itemType = ItemType.FOUND,
                            status = ItemStatus.REMOVED,
                            categoryId = 3L,
                            categoryName = "Documents",
                            locationName = "Colombo 01",
                            city = "Colombo 01",
                            eventDate = "2026-12-28"
                        )
                    )
                ),
                onSearchQueryChange = {},
                onFilterSelected = {},
                onClearFiltersClick = {},
                onLoadMore = {},
                onRetryClick = {},
                onItemClick = {},
                onCloseItemClick = {},
                onReopenOrRestoreClick = {},
                onRequestRemoveClick = {},
                onDismissRemoveDialog = {},
                onConfirmRemoveClick = {}
            )
        }
    }
}
