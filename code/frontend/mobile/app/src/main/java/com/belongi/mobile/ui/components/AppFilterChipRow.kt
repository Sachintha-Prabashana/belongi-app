package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.ui.theme.BelongiTheme

@Immutable
data class AppFilterChipItem(
    val id: String,
    val label: String,
    val isSelected: Boolean
)

/**
 * Reusable horizontal scrollable filter chip strip matching Belongi Light & Dark tokens.
 */
@Composable
fun AppFilterChipRow(
    chips: List<AppFilterChipItem>,
    onChipSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val colorScheme = MaterialTheme.colorScheme

    LazyRow(
        modifier = modifier,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(chips, key = { it.id }) { chip ->
            val containerColor = if (chip.isSelected) {
                colorScheme.primaryContainer
            } else {
                colorScheme.surfaceVariant
            }
            val labelColor = if (chip.isSelected) {
                colorScheme.onPrimaryContainer
            } else {
                colorScheme.onSurfaceVariant
            }

            Surface(
                onClick = { onChipSelected(chip.id) },
                shape = CircleShape,
                color = containerColor
            ) {
                Text(
                    text = chip.label,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (chip.isSelected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = labelColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Preview(name = "AppFilterChipRow — Light", showBackground = true)
@Preview(name = "AppFilterChipRow — Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppFilterChipRowPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            AppFilterChipRow(
                chips = listOf(
                    AppFilterChipItem("all", "All (12)", true),
                    AppFilterChipItem("active", "Active (10)", false),
                    AppFilterChipItem("inactive", "Inactive (2)", false),
                    AppFilterChipItem("root", "Root only", false)
                ),
                onChipSelected = {},
                contentPadding = PaddingValues(16.dp)
            )
        }
    }
}
