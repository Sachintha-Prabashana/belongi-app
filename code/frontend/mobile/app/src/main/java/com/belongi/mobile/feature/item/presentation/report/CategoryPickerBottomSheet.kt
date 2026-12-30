package com.belongi.mobile.feature.item.presentation.report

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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.belongi.mobile.R
import com.belongi.mobile.feature.category.domain.model.CategoryNode
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
import com.belongi.mobile.ui.components.AppEmptyState
import com.belongi.mobile.ui.components.AppSearchField
import com.belongi.mobile.ui.theme.BelongiTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryPickerBottomSheet(
    categories: List<CategoryNode>,
    selectedCategoryId: Long?,
    isLoading: Boolean,
    isError: Boolean,
    onSelectCategory: (id: Long, displayLabel: String) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = isSystemInDarkTheme()
    val colorScheme = MaterialTheme.colorScheme

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surface,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        CategoryPickerSheetContent(
            categories = categories,
            selectedCategoryId = selectedCategoryId,
            isLoading = isLoading,
            isError = isError,
            onSelectCategory = onSelectCategory,
            onRetry = onRetry
        )
    }
}

@Composable
internal fun CategoryPickerSheetContent(
    categories: List<CategoryNode>,
    selectedCategoryId: Long?,
    isLoading: Boolean,
    isError: Boolean,
    onSelectCategory: (id: Long, displayLabel: String) -> Unit,
    onRetry: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val border = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var expandedRootIds by remember {
        val initialExpanded = categories
            .filter { root -> root.subcategories.any { it.id == selectedCategoryId } }
            .map { it.id }
            .toSet()
        mutableStateOf(initialExpanded)
    }

    val normalizedQuery = searchQuery.trim()
    val filteredRoots = remember(categories, normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            categories
        } else {
            categories.mapNotNull { root ->
                val rootMatches = root.name.contains(normalizedQuery, ignoreCase = true)
                val matchingChildren = root.subcategories.filter { child ->
                    child.name.contains(normalizedQuery, ignoreCase = true)
                }
                when {
                    matchingChildren.isNotEmpty() -> root.copy(subcategories = matchingChildren)
                    rootMatches -> root
                    else -> null
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 560.dp)
            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stringResource(R.string.category_picker_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.category_picker_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        if (!isLoading && !isError && categories.isNotEmpty()) {
            AppSearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = stringResource(R.string.category_picker_search_placeholder)
            )
        }

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = colorScheme.primary)
                }
            }

            isError -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.category_picker_load_error),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    AppButton(
                        text = stringResource(R.string.admin_category_retry),
                        onClick = onRetry,
                        variant = AppButtonVariant.SECONDARY
                    )
                }
            }

            filteredRoots.isEmpty() -> {
                AppEmptyState(
                    icon = painterResource(R.drawable.ic_tag),
                    title = stringResource(R.string.category_picker_empty_title),
                    subtitle = stringResource(R.string.category_picker_empty_subtitle)
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredRoots, key = { it.id }) { root ->
                        val hasChildren = root.subcategories.isNotEmpty()
                        val isExpanded = normalizedQuery.isNotEmpty() || root.id in expandedRootIds
                        val isRootSelected = selectedCategoryId == root.id

                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = colorScheme.surface,
                            border = border,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (hasChildren) {
                                                expandedRootIds = if (root.id in expandedRootIds) {
                                                    expandedRootIds - root.id
                                                } else {
                                                    expandedRootIds + root.id
                                                }
                                            } else {
                                                onSelectCategory(root.id, root.name)
                                            }
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_tag),
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = colorScheme.onPrimaryContainer
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = root.name,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (!root.description.isNullOrBlank()) {
                                            Text(
                                                text = root.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    if (!hasChildren && isRootSelected) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_check),
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                            tint = colorScheme.primary
                                        )
                                    } else if (hasChildren) {
                                        IconButton(
                                            onClick = {
                                                expandedRootIds = if (root.id in expandedRootIds) {
                                                    expandedRootIds - root.id
                                                } else {
                                                    expandedRootIds + root.id
                                                }
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                painter = painterResource(
                                                    if (isExpanded) R.drawable.ic_chevron_up else R.drawable.ic_chevron_down
                                                ),
                                                contentDescription = stringResource(
                                                    if (isExpanded) R.string.cd_collapse_category else R.string.cd_expand_category
                                                ),
                                                modifier = Modifier.size(16.dp),
                                                tint = colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                AnimatedVisibility(visible = hasChildren && isExpanded) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 16.dp, end = 12.dp, bottom = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        CategoryChildOptionRow(
                                            label = stringResource(
                                                R.string.category_picker_general_option,
                                                root.name
                                            ),
                                            isSelected = isRootSelected,
                                            onClick = { onSelectCategory(root.id, root.name) }
                                        )

                                        root.subcategories.forEach { child ->
                                            val displayLabel = "${root.name} · ${child.name}"
                                            CategoryChildOptionRow(
                                                label = child.name,
                                                isSelected = selectedCategoryId == child.id,
                                                onClick = { onSelectCategory(child.id, displayLabel) }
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
}

@Composable
private fun CategoryChildOptionRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val bgColor = if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceVariant.copy(alpha = 0.55f)
    val contentColor = if (isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurface

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = bgColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_corner_down_right),
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = if (isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = contentColor,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isSelected) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Preview(name = "CategoryPickerSheet — Light", showBackground = true, widthDp = 390)
@Preview(
    name = "CategoryPickerSheet — Dark",
    showBackground = true,
    widthDp = 390,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun CategoryPickerSheetPreview() {
    BelongiTheme {
        val cs = MaterialTheme.colorScheme
        Surface(color = cs.surface) {
            Column {
                Spacer(modifier = Modifier.height(8.dp))
                CategoryPickerSheetContent(
                    categories = listOf(
                        CategoryNode(
                            id = 1L,
                            name = "Wallets & Purses",
                            description = "Leather wallets, cardholders, and purses",
                            subcategories = listOf(
                                CategoryNode(id = 11L, name = "Bifold Wallets", parentId = 1L),
                                CategoryNode(id = 12L, name = "Cardholders", parentId = 1L)
                            )
                        ),
                        CategoryNode(
                            id = 2L,
                            name = "Keys",
                            description = "House keys, car fobs, and keychains"
                        )
                    ),
                    selectedCategoryId = 11L,
                    isLoading = false,
                    isError = false,
                    onSelectCategory = { _, _ -> },
                    onRetry = {}
                )
            }
        }
    }
}
