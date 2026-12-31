package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.feature.category.domain.model.CategoryNode
import com.belongi.mobile.ui.theme.BelongiTheme

/**
 * Feature-agnostic category filter bottom sheet matching AppLocationFilterSheet styling.
 * Shows an inline search box automatically when there are more than 6 categories.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppCategoryFilterSheet(
    categories: List<CategoryNode>,
    selectedCategoryId: Long?,
    onSelectCategory: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surface,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        AppCategoryFilterSheetContent(
            categories = categories,
            selectedCategoryId = selectedCategoryId,
            onSelectCategory = onSelectCategory
        )
    }
}

@Composable
internal fun AppCategoryFilterSheetContent(
    categories: List<CategoryNode>,
    selectedCategoryId: Long?,
    onSelectCategory: (Long?) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val filteredCategories = remember(categories, searchQuery) {
        val trimmed = searchQuery.trim()
        if (trimmed.isEmpty()) {
            categories
        } else {
            categories.filter { it.name.contains(trimmed, ignoreCase = true) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.category_filter_title),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        if (categories.size > SEARCH_THRESHOLD) {
            AppSearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = stringResource(R.string.category_filter_search_placeholder)
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 380.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (searchQuery.isBlank()) {
                item(key = "cat_filter_all") {
                    CategoryOptionRow(
                        label = stringResource(R.string.explore_filter_category_all),
                        isSelected = selectedCategoryId == null,
                        onClick = { onSelectCategory(null) }
                    )
                }
            }

            items(
                items = filteredCategories,
                key = { "cat_filter_${it.id}" }
            ) { category ->
                CategoryOptionRow(
                    label = category.name,
                    isSelected = selectedCategoryId == category.id,
                    onClick = { onSelectCategory(category.id) }
                )
            }

            if (filteredCategories.isEmpty()) {
                item(key = "cat_filter_empty") {
                    Text(
                        text = stringResource(R.string.category_filter_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryOptionRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) cs.primaryContainer else Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_tag),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (isSelected) cs.onPrimaryContainer else cs.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (isSelected) cs.onPrimaryContainer else cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (isSelected) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = cs.onPrimaryContainer
                )
            }
        }
    }
}

private const val SEARCH_THRESHOLD = 6

@Preview(name = "AppCategoryFilterSheet — Light", showBackground = true, widthDp = 390)
@Preview(
    name = "AppCategoryFilterSheet — Dark",
    showBackground = true,
    widthDp = 390,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AppCategoryFilterSheetPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            AppCategoryFilterSheetContent(
                categories = listOf(
                    CategoryNode(id = 1L, name = "Bags & Backpacks"),
                    CategoryNode(id = 2L, name = "Documents"),
                    CategoryNode(id = 3L, name = "Electronics"),
                    CategoryNode(id = 4L, name = "Eyewear"),
                    CategoryNode(id = 5L, name = "IDs & Cards"),
                    CategoryNode(id = 6L, name = "Keys"),
                    CategoryNode(id = 7L, name = "Wallets & Purses")
                ),
                selectedCategoryId = 3L,
                onSelectCategory = {}
            )
        }
    }
}
