package com.belongi.mobile.feature.item.presentation.explore

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.belongi.mobile.R
import com.belongi.mobile.feature.category.domain.model.CategoryNode
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemSummary
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.presentation.detail.ItemDetailRoute
import com.belongi.mobile.feature.item.presentation.rememberRelativeTimeLabel
import com.belongi.mobile.feature.item.presentation.toPillStyle
import com.belongi.mobile.ui.components.AppAlertBanner
import com.belongi.mobile.ui.components.AppBannerVariant
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
import com.belongi.mobile.ui.components.AppCategoryFilterSheet
import com.belongi.mobile.ui.components.AppEmptyState
import com.belongi.mobile.ui.components.AppItemGridCard
import com.belongi.mobile.ui.components.AppItemRowCard
import com.belongi.mobile.ui.components.AppLocationFilterSheet
import com.belongi.mobile.ui.components.AppSearchField
import com.belongi.mobile.ui.components.AppSegmentOption
import com.belongi.mobile.ui.components.AppSegmentedToggle
import com.belongi.mobile.ui.components.AppTopBar
import com.belongi.mobile.ui.layout.AppDetailEmptyPane
import com.belongi.mobile.ui.layout.AppSplitPane
import com.belongi.mobile.ui.layout.LocalAppWindowSize
import com.belongi.mobile.ui.theme.BelongiTheme

@Composable
fun ExploreRoute(
    initialFilter: ExploreInitialFilter,
    refreshSignal: Int = 0,
    onBackClick: () -> Unit,
    onItemClick: (Long) -> Unit,
    viewModel: ExploreViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val windowSize = LocalAppWindowSize.current
    var selectedItemId by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(initialFilter) {
        viewModel.initialize(initialFilter)
    }

    LaunchedEffect(refreshSignal) {
        if (refreshSignal > 0) {
            viewModel.loadFirstPage(scrollToTop = false)
        }
    }

    // Auto-select the first visible item on Expanded tablets when nothing is selected yet.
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
                    viewModel.loadFirstPage(scrollToTop = false)
                }
            )
        } else {
            AppDetailEmptyPane(
                icon = painterResource(R.drawable.ic_package_search),
                title = stringResource(R.string.explore_detail_empty_title),
                subtitle = stringResource(R.string.explore_detail_empty_subtitle)
            )
        }
    }

    ExploreScreen(
        uiState = uiState,
        selectedItemId = if (windowSize.isExpanded) selectedItemId else null,
        onBackClick = onBackClick,
        onSearchQueryChange = viewModel::onSearchQueryChanged,
        onTypeSelected = viewModel::onTypeSelected,
        onCategorySelected = viewModel::onCategorySelected,
        onOpenCategorySheet = viewModel::onOpenCategorySheet,
        onDismissCategorySheet = viewModel::onDismissCategorySheet,
        onOpenLocationSheet = viewModel::onOpenLocationSheet,
        onDismissLocationSheet = viewModel::onDismissLocationSheet,
        onSelectCity = viewModel::onCitySelected,
        onClearFiltersClick = viewModel::onClearAllFilters,
        onToggleViewMode = viewModel::onToggleViewMode,
        onLoadMore = viewModel::loadNextPage,
        onRetryClick = { viewModel.loadFirstPage(scrollToTop = false) },
        onItemClick = { clickedId ->
            if (windowSize.isExpanded) {
                selectedItemId = clickedId
            } else {
                onItemClick(clickedId)
            }
        },
        detailPane = if (windowSize.isExpanded) detailPaneContent else null
    )
}

@Composable
fun ExploreScreen(
    uiState: ExploreUiState,
    onBackClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onTypeSelected: (ItemType?) -> Unit,
    onCategorySelected: (Long?) -> Unit,
    onOpenCategorySheet: () -> Unit,
    onDismissCategorySheet: () -> Unit,
    onOpenLocationSheet: () -> Unit,
    onDismissLocationSheet: () -> Unit,
    onSelectCity: (String?) -> Unit,
    onClearFiltersClick: () -> Unit,
    onToggleViewMode: (Boolean) -> Unit,
    onLoadMore: () -> Unit,
    onRetryClick: () -> Unit,
    onItemClick: (Long) -> Unit,
    selectedItemId: Long? = null,
    detailPane: (@Composable () -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val border = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)
    val listState = rememberLazyListState()
    val windowSize = LocalAppWindowSize.current
    val gridColumns = if (windowSize.isMedium && detailPane == null) 3 else 2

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

    val subtitle = if (uiState.selectedCity != null) {
        stringResource(
            R.string.explore_top_subtitle_city,
            uiState.totalElements.toInt(),
            uiState.selectedCity
        )
    } else {
        stringResource(R.string.explore_top_subtitle_all, uiState.totalElements.toInt())
    }

    val listContent: @Composable () -> Unit = {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "explore_search") {
                AppSearchField(
                    query = uiState.searchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = stringResource(R.string.explore_search_placeholder),
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            item(key = "explore_type_toggle") {
                val selectedSegmentId = when (uiState.selectedType) {
                    null -> TYPE_CHIP_ALL
                    ItemType.LOST -> ItemType.LOST.name
                    ItemType.FOUND -> ItemType.FOUND.name
                }
                AppSegmentedToggle(
                    options = listOf(
                        AppSegmentOption(
                            id = TYPE_CHIP_ALL,
                            label = stringResource(R.string.explore_filter_type_all)
                        ),
                        AppSegmentOption(
                            id = ItemType.LOST.name,
                            label = stringResource(R.string.explore_filter_type_lost)
                        ),
                        AppSegmentOption(
                            id = ItemType.FOUND.name,
                            label = stringResource(R.string.explore_filter_type_found)
                        )
                    ),
                    selectedId = selectedSegmentId,
                    onOptionSelected = { id ->
                        when (id) {
                            TYPE_CHIP_ALL -> onTypeSelected(null)
                            ItemType.LOST.name -> onTypeSelected(ItemType.LOST)
                            ItemType.FOUND.name -> onTypeSelected(ItemType.FOUND)
                        }
                    },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            item(key = "explore_filter_pills") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (uiState.categories.isNotEmpty()) {
                        FilterDropdownPill(
                            label = uiState.selectedCategoryName
                                ?: stringResource(R.string.explore_filter_category_label),
                            leadingIconRes = R.drawable.ic_tag,
                            isActive = uiState.selectedCategoryId != null,
                            border = border,
                            contentDescription = stringResource(R.string.cd_explore_category_filter),
                            clearContentDescription = stringResource(R.string.cd_explore_clear_category),
                            onClick = onOpenCategorySheet,
                            onClearClick = { onCategorySelected(null) }
                        )
                    }

                    FilterDropdownPill(
                        label = uiState.selectedCity
                            ?: stringResource(R.string.explore_filter_city_all),
                        leadingIconRes = R.drawable.ic_map_pin,
                        isActive = uiState.selectedCity != null,
                        border = border,
                        contentDescription = stringResource(R.string.cd_explore_location_filter),
                        clearContentDescription = stringResource(R.string.cd_explore_clear_location),
                        onClick = onOpenLocationSheet,
                        onClearClick = { onSelectCity(null) }
                    )

                    if (uiState.hasActiveFilters) {
                        Text(
                            text = stringResource(R.string.explore_filter_clear),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colorScheme.primary,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(role = Role.Button, onClick = onClearFiltersClick)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            if (!uiState.isLoading && uiState.loadErrorRes == null && uiState.items.isNotEmpty()) {
                item(key = "explore_results_bar") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (uiState.totalElements == 1L) {
                                stringResource(R.string.explore_results_count_single)
                            } else {
                                stringResource(
                                    R.string.explore_results_count,
                                    uiState.totalElements.toInt()
                                )
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colorScheme.onSurfaceVariant
                        )

                        // Grid / List segmented toggle (matches belongi-ui.pen sEUkV)
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = colorScheme.surface,
                            border = border
                        ) {
                            Row(modifier = Modifier.padding(3.dp)) {
                                ViewModeToggleTile(
                                    iconRes = R.drawable.ic_layout_grid,
                                    contentDescription = stringResource(R.string.cd_explore_grid_view),
                                    isActive = uiState.isGridMode,
                                    onClick = { onToggleViewMode(true) }
                                )
                                ViewModeToggleTile(
                                    iconRes = R.drawable.ic_list,
                                    contentDescription = stringResource(R.string.cd_explore_list_view),
                                    isActive = !uiState.isGridMode,
                                    onClick = { onToggleViewMode(false) }
                                )
                            }
                        }
                    }
                }
            }

            when {
                uiState.isLoading -> {
                    item(key = "explore_loading") {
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
                    item(key = "explore_error") {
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
                    item(key = "explore_empty") {
                        AppEmptyState(
                            icon = painterResource(R.drawable.ic_search_x),
                            title = stringResource(R.string.explore_empty_title),
                            subtitle = stringResource(
                                if (uiState.hasActiveFilters) {
                                    R.string.explore_empty_filtered_subtitle
                                } else {
                                    R.string.explore_empty_unfiltered_subtitle
                                }
                            ),
                            primaryActionLabel = if (uiState.hasActiveFilters) {
                                stringResource(R.string.explore_clear_filters_button)
                            } else {
                                null
                            },
                            onPrimaryActionClick = if (uiState.hasActiveFilters) {
                                onClearFiltersClick
                            } else {
                                null
                            }
                        )
                    }
                }

                uiState.isGridMode && detailPane == null -> {
                    val rows = uiState.items.chunked(gridColumns)
                    items(
                        items = rows,
                        key = { pair -> "grid_row_${pair.first().id}" }
                    ) { rowItems ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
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
                            repeat(gridColumns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                else -> {
                    items(
                        items = uiState.items,
                        key = { item -> "list_row_${item.id}" }
                    ) { item ->
                        val pill = item.itemType.toPillStyle()
                        val relTime = rememberRelativeTimeLabel(
                            createdAtIso = item.createdAt,
                            fallbackEventDate = item.eventDate
                        )
                        AppItemRowCard(
                            title = item.title,
                            subtitle = "${item.locationName} · ${item.city} · $relTime",
                            badgeText = pill.label,
                            badgeContainerColor = pill.containerColor,
                            badgeContentColor = pill.contentColor,
                            thumbnailModel = item.thumbnailUrl,
                            showChevron = true,
                            onClick = { onItemClick(item.id) },
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                }
            }

            if (uiState.isLoadingMore) {
                item(key = "explore_load_more_spinner") {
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
                item(key = "explore_load_more_error") {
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

    if (detailPane != null) {
        AppSplitPane(
            listPaneWidth = 410.dp,
            listPane = {
                Scaffold(
                    containerColor = colorScheme.background,
                    topBar = {
                        AppTopBar(
                            title = stringResource(R.string.explore_top_title),
                            subtitle = subtitle,
                            onBackClick = onBackClick
                        )
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        listContent()
                    }
                }
            },
            detailPane = detailPane
        )
    } else {
        Scaffold(
            containerColor = colorScheme.background,
            topBar = {
                AppTopBar(
                    title = stringResource(R.string.explore_top_title),
                    subtitle = subtitle,
                    onBackClick = onBackClick
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                listContent()
            }
        }
    }

    if (uiState.isCategorySheetOpen) {
        AppCategoryFilterSheet(
            categories = uiState.categories,
            selectedCategoryId = uiState.selectedCategoryId,
            onSelectCategory = onCategorySelected,
            onDismiss = onDismissCategorySheet
        )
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
private fun FilterDropdownPill(
    label: String,
    leadingIconRes: Int,
    isActive: Boolean,
    border: BorderStroke?,
    contentDescription: String,
    clearContentDescription: String,
    onClick: () -> Unit,
    onClearClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val contentColor = if (isActive) cs.onPrimaryContainer else cs.onSurface
    val iconTint = if (isActive) {
        cs.onPrimaryContainer
    } else if (leadingIconRes == R.drawable.ic_map_pin) {
        cs.primary
    } else {
        cs.onSurfaceVariant
    }

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (isActive) cs.primaryContainer else cs.surface,
        border = if (isActive) null else border
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                painter = painterResource(leadingIconRes),
                contentDescription = contentDescription,
                modifier = Modifier.size(14.dp),
                tint = iconTint
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isActive) {
                Icon(
                    painter = painterResource(R.drawable.ic_x),
                    contentDescription = clearContentDescription,
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onClearClick),
                    tint = cs.onPrimaryContainer
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_down),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = cs.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ViewModeToggleTile(
    iconRes: Int,
    contentDescription: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = if (isActive) cs.primaryContainer else Color.Transparent,
        modifier = Modifier
            .size(34.dp)
            .clip(MaterialTheme.shapes.extraSmall)
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                modifier = Modifier.size(16.dp),
                tint = if (isActive) cs.onPrimaryContainer else cs.onSurfaceVariant
            )
        }
    }
}

private const val TYPE_CHIP_ALL = "all_types"

@Preview(name = "Explore Grid — Light", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "Explore Empty — Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ExploreScreenPreview() {
    BelongiTheme {
        val isDark = isSystemInDarkTheme()
        ExploreScreen(
            uiState = ExploreUiState(
                isLoading = false,
                searchQuery = if (isDark) "umbrella" else "",
                selectedCity = "Colombo 07",
                categories = listOf(
                    CategoryNode(id = 1L, name = "Wallets"),
                    CategoryNode(id = 2L, name = "Phones")
                ),
                totalElements = if (isDark) 0L else 2L,
                items = if (isDark) {
                    emptyList()
                } else {
                    listOf(
                        ItemSummary(
                            id = 1L,
                            title = "Black leather wallet",
                            itemType = ItemType.FOUND,
                            status = ItemStatus.OPEN,
                            categoryId = 1L,
                            categoryName = "Wallets",
                            locationName = "City Park",
                            city = "Colombo 07",
                            eventDate = "2026-12-30"
                        ),
                        ItemSummary(
                            id = 2L,
                            title = "Blue backpack",
                            itemType = ItemType.LOST,
                            status = ItemStatus.OPEN,
                            categoryId = 2L,
                            categoryName = "Bags",
                            locationName = "Univ. of Colombo",
                            city = "Colombo 07",
                            eventDate = "2026-12-29"
                        )
                    )
                }
            ),
            onBackClick = {},
            onSearchQueryChange = {},
            onTypeSelected = {},
            onCategorySelected = {},
            onOpenCategorySheet = {},
            onDismissCategorySheet = {},
            onOpenLocationSheet = {},
            onDismissLocationSheet = {},
            onSelectCity = {},
            onClearFiltersClick = {},
            onToggleViewMode = {},
            onLoadMore = {},
            onRetryClick = {},
            onItemClick = {}
        )
    }
}
