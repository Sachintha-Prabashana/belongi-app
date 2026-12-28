package com.belongi.mobile.feature.admin.category.presentation

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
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
import com.belongi.mobile.feature.admin.category.domain.model.AdminCategory
import com.belongi.mobile.feature.admin.category.domain.model.AdminCategoryNode
import com.belongi.mobile.feature.admin.category.domain.model.CategoryFilter
import com.belongi.mobile.ui.components.AppAlertBanner
import com.belongi.mobile.ui.components.AppBannerVariant
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
import com.belongi.mobile.ui.components.AppFilterChipItem
import com.belongi.mobile.ui.components.AppFilterChipRow
import com.belongi.mobile.ui.components.AppSearchField
import com.belongi.mobile.ui.components.AppStatusPill
import com.belongi.mobile.ui.components.AppSwipeRevealCard
import com.belongi.mobile.ui.theme.BelongiTheme

@Composable
fun AdminCategoriesRoute(
    onCategoriesCountUpdated: (Int) -> Unit,
    refreshSignal: Int = 0,
    viewModel: AdminCategoriesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.totalCount) {
        if (!uiState.isLoading) {
            onCategoriesCountUpdated(uiState.totalCount)
        }
    }

    LaunchedEffect(refreshSignal) {
        if (refreshSignal > 0) {
            viewModel.loadCategories(isRefresh = true)
        }
    }

    AdminCategoriesScreen(
        uiState = uiState,
        onSearchQueryChange = viewModel::onSearchQueryChanged,
        onFilterSelected = viewModel::onFilterSelected,
        onToggleExpand = viewModel::onToggleExpand,
        onRevealChanged = viewModel::onCategoryRevealChanged,
        onRetryClick = { viewModel.loadCategories(isRefresh = false) },
        onAddCategoryClick = viewModel::onOpenAddSheet,
        onEditCategoryClick = viewModel::onOpenEditSheet,
        onDeleteCategoryClick = viewModel::onRequestDelete,
        onDismissFormSheet = viewModel::onDismissFormSheet,
        onFormNameChanged = viewModel::onFormNameChanged,
        onFormDescriptionChanged = viewModel::onFormDescriptionChanged,
        onFormParentSelected = viewModel::onFormParentSelected,
        onFormActiveChanged = viewModel::onFormActiveChanged,
        onSaveCategoryClick = viewModel::onSaveCategory,
        onConfirmDeleteClick = viewModel::onConfirmDelete,
        onDeactivateInsteadClick = viewModel::onDeactivateInstead,
        onDismissDeleteDialog = viewModel::onDismissDeleteDialog
    )
}

@Composable
fun AdminCategoriesScreen(
    uiState: AdminCategoriesUiState,
    onSearchQueryChange: (String) -> Unit,
    onFilterSelected: (CategoryFilter) -> Unit,
    onToggleExpand: (Long) -> Unit,
    onRevealChanged: (Long, Boolean) -> Unit,
    onRetryClick: () -> Unit,
    onAddCategoryClick: () -> Unit,
    onEditCategoryClick: (AdminCategory) -> Unit,
    onDeleteCategoryClick: (AdminCategory) -> Unit,
    onDismissFormSheet: () -> Unit,
    onFormNameChanged: (String) -> Unit,
    onFormDescriptionChanged: (String) -> Unit,
    onFormParentSelected: (Long?) -> Unit,
    onFormActiveChanged: (Boolean) -> Unit,
    onSaveCategoryClick: () -> Unit,
    onConfirmDeleteClick: () -> Unit,
    onDeactivateInsteadClick: () -> Unit,
    onDismissDeleteDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val cardBorder = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppSearchField(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = stringResource(R.string.admin_category_search_placeholder),
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            AppFilterChipRow(
                chips = listOf(
                    AppFilterChipItem(
                        id = CategoryFilter.ALL.name,
                        label = stringResource(R.string.admin_category_filter_all, uiState.totalCount),
                        isSelected = uiState.selectedFilter == CategoryFilter.ALL
                    ),
                    AppFilterChipItem(
                        id = CategoryFilter.ACTIVE.name,
                        label = stringResource(R.string.admin_category_filter_active, uiState.activeCount),
                        isSelected = uiState.selectedFilter == CategoryFilter.ACTIVE
                    ),
                    AppFilterChipItem(
                        id = CategoryFilter.INACTIVE.name,
                        label = stringResource(R.string.admin_category_filter_inactive, uiState.inactiveCount),
                        isSelected = uiState.selectedFilter == CategoryFilter.INACTIVE
                    ),
                    AppFilterChipItem(
                        id = CategoryFilter.ROOT_ONLY.name,
                        label = stringResource(R.string.admin_category_filter_root),
                        isSelected = uiState.selectedFilter == CategoryFilter.ROOT_ONLY
                    )
                ),
                onChipSelected = { id ->
                    CategoryFilter.entries.firstOrNull { it.name == id }?.let(onFilterSelected)
                },
                contentPadding = PaddingValues(horizontal = 20.dp)
            )

            if (uiState.banner != null) {
                AppAlertBanner(
                    message = stringResource(uiState.banner.messageRes),
                    variant = uiState.banner.variant,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = colorScheme.primary)
                    }
                }

                uiState.loadErrorRes != null -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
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

                uiState.visibleNodes.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_folder_tree),
                                contentDescription = null,
                                modifier = Modifier.size(36.dp),
                                tint = BelongiTheme.colors.textMuted
                            )
                            Text(
                                text = stringResource(R.string.admin_category_empty_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = colorScheme.onBackground
                            )
                            Text(
                                text = stringResource(R.string.admin_category_empty_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                else -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_move_left),
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = BelongiTheme.colors.textMuted
                        )
                        Text(
                            text = stringResource(R.string.admin_category_swipe_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = BelongiTheme.colors.textMuted
                        )
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            bottom = 96.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.visibleNodes, key = { it.category.id }) { node ->
                            val isExpanded = node.category.id in uiState.expandedRootIds
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                AppSwipeRevealCard(
                                    isRevealed = uiState.revealedCategoryId == node.category.id,
                                    onRevealChange = { revealed -> onRevealChanged(node.category.id, revealed) },
                                    editLabel = stringResource(R.string.admin_category_action_edit),
                                    editIcon = painterResource(R.drawable.ic_pencil),
                                    onEditClick = { onEditCategoryClick(node.category) },
                                    deleteLabel = stringResource(R.string.admin_category_action_delete),
                                    deleteIcon = painterResource(R.drawable.ic_trash_2),
                                    onDeleteClick = { onDeleteCategoryClick(node.category) }
                                ) {
                                    RootCategoryCard(
                                        category = node.category,
                                        subcategoryCount = node.subcategories.size,
                                        isExpanded = isExpanded,
                                        border = cardBorder,
                                        onToggleExpand = {
                                            if (node.subcategories.isNotEmpty()) {
                                                onToggleExpand(node.category.id)
                                            }
                                        }
                                    )
                                }

                                AnimatedVisibility(visible = isExpanded && node.subcategories.isNotEmpty()) {
                                    Column(
                                        modifier = Modifier.padding(start = 18.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        node.subcategories.forEach { child ->
                                            AppSwipeRevealCard(
                                                isRevealed = uiState.revealedCategoryId == child.id,
                                                onRevealChange = { revealed -> onRevealChanged(child.id, revealed) },
                                                editLabel = stringResource(R.string.admin_category_action_edit),
                                                editIcon = painterResource(R.drawable.ic_pencil),
                                                onEditClick = { onEditCategoryClick(child) },
                                                deleteLabel = stringResource(R.string.admin_category_action_delete),
                                                deleteIcon = painterResource(R.drawable.ic_trash_2),
                                                onDeleteClick = { onDeleteCategoryClick(child) }
                                            ) {
                                                SubcategoryRowCard(
                                                    category = child,
                                                    border = cardBorder
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onAddCategoryClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 16.dp),
            shape = CircleShape,
            containerColor = colorScheme.primary,
            contentColor = colorScheme.onPrimary,
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_plus),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.admin_category_fab_add),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        )
    }

    if (uiState.formSheet != null) {
        AdminCategoryFormSheet(
            state = uiState.formSheet,
            onNameChanged = onFormNameChanged,
            onDescriptionChanged = onFormDescriptionChanged,
            onParentSelected = onFormParentSelected,
            onActiveChanged = onFormActiveChanged,
            onSaveClick = onSaveCategoryClick,
            onDismiss = onDismissFormSheet
        )
    }

    if (uiState.deleteDialog != null) {
        AdminCategoryDeleteDialog(
            state = uiState.deleteDialog,
            onConfirmDelete = onConfirmDeleteClick,
            onDeactivateInstead = onDeactivateInsteadClick,
            onDismiss = onDismissDeleteDialog
        )
    }
}

@Composable
private fun RootCategoryCard(
    category: AdminCategory,
    subcategoryCount: Int,
    isExpanded: Boolean,
    border: BorderStroke?,
    onToggleExpand: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val iconContainer = if (category.isActive) colorScheme.primaryContainer else colorScheme.surfaceVariant
    val iconTint = if (category.isActive) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant
    val badgeBg = if (category.isActive) colorScheme.secondaryContainer else colorScheme.tertiaryContainer
    val badgeFg = if (category.isActive) colorScheme.onSecondaryContainer else colorScheme.onTertiaryContainer

    val metaText = when (subcategoryCount) {
        0 -> stringResource(R.string.admin_category_root_empty_meta)
        1 -> stringResource(R.string.admin_category_root_single_meta, 1)
        else -> stringResource(R.string.admin_category_root_meta, subcategoryCount)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = subcategoryCount > 0, onClick = onToggleExpand),
        shape = MaterialTheme.shapes.medium,
        color = colorScheme.surface,
        border = border
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(iconContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_tag),
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                            tint = iconTint
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = metaText,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppStatusPill(
                        text = stringResource(
                            if (category.isActive) {
                                R.string.admin_category_badge_active
                            } else {
                                R.string.admin_category_badge_inactive
                            }
                        ),
                        containerColor = badgeBg,
                        contentColor = badgeFg
                    )
                    if (subcategoryCount > 0) {
                        Icon(
                            painter = painterResource(
                                if (isExpanded) R.drawable.ic_chevron_up else R.drawable.ic_chevron_down
                            ),
                            contentDescription = stringResource(
                                if (isExpanded) R.string.cd_collapse_category else R.string.cd_expand_category
                            ),
                            modifier = Modifier.size(17.dp),
                            tint = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (!category.description.isNullOrBlank()) {
                Text(
                    text = category.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SubcategoryRowCard(
    category: AdminCategory,
    border: BorderStroke?
) {
    val colorScheme = MaterialTheme.colorScheme
    val badgeBg = if (category.isActive) colorScheme.secondaryContainer else colorScheme.tertiaryContainer
    val badgeFg = if (category.isActive) colorScheme.onSecondaryContainer else colorScheme.onTertiaryContainer

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = colorScheme.surfaceVariant,
        border = border
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_corner_down_right),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = colorScheme.onSurfaceVariant
                )
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            AppStatusPill(
                text = stringResource(
                    if (category.isActive) {
                        R.string.admin_category_badge_active
                    } else {
                        R.string.admin_category_badge_inactive
                    }
                ),
                containerColor = badgeBg,
                contentColor = badgeFg
            )
        }
    }
}

@Preview(name = "AdminCategories — Light", showBackground = true, widthDp = 390, heightDp = 720)
@Preview(
    name = "AdminCategories — Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 720,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AdminCategoriesScreenPreview() {
    val wallets = AdminCategory(1L, "Wallets & Purses", "Leather wallets, cardholders, and purses", isActive = true)
    val bifold = AdminCategory(11L, "Leather & Bifold Wallets", parentId = 1L, parentName = "Wallets & Purses", isActive = true)
    val electronics = AdminCategory(2L, "Electronics", "Laptops, earbuds, and chargers", isActive = true)
    val seasonal = AdminCategory(3L, "Seasonal Gear", "Hidden from regular users", isActive = false)

    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            AdminCategoriesScreen(
                uiState = AdminCategoriesUiState(
                    isLoading = false,
                    allCategories = listOf(wallets, bifold, electronics, seasonal),
                    visibleNodes = listOf(
                        AdminCategoryNode(wallets, listOf(bifold)),
                        AdminCategoryNode(electronics),
                        AdminCategoryNode(seasonal)
                    ),
                    expandedRootIds = setOf(1L),
                    revealedCategoryId = 2L,
                    totalCount = 4,
                    activeCount = 3,
                    inactiveCount = 1
                ),
                onSearchQueryChange = {},
                onFilterSelected = {},
                onToggleExpand = {},
                onRevealChanged = { _, _ -> },
                onRetryClick = {},
                onAddCategoryClick = {},
                onEditCategoryClick = {},
                onDeleteCategoryClick = {},
                onDismissFormSheet = {},
                onFormNameChanged = {},
                onFormDescriptionChanged = {},
                onFormParentSelected = {},
                onFormActiveChanged = {},
                onSaveCategoryClick = {},
                onConfirmDeleteClick = {},
                onDeactivateInsteadClick = {},
                onDismissDeleteDialog = {}
            )
        }
    }
}
