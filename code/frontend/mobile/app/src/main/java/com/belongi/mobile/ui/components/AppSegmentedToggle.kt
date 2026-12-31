package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.ui.theme.BelongiTheme

data class AppSegmentOption(
    val id: String,
    val label: String
)

/**
 * 2-segment activity pill toggle matching belongi-ui.pen (nyooO & clm02L / clm02D).
 */
@Composable
fun AppSegmentedToggle(
    options: List<AppSegmentOption>,
    selectedId: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp),
        shape = MaterialTheme.shapes.small,
        color = colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEach { option ->
                val isSelected = option.id == selectedId
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(MaterialTheme.shapes.extraSmall)
                        .clickable(
                            role = Role.Tab,
                            onClick = { onOptionSelected(option.id) }
                        ),
                    shape = MaterialTheme.shapes.extraSmall,
                    color = if (isSelected) colorScheme.surface else colorScheme.surfaceVariant
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            color = if (isSelected) {
                                colorScheme.onSurface
                            } else {
                                colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "AppSegmentedToggle — Light", showBackground = true)
@Preview(
    name = "AppSegmentedToggle — Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AppSegmentedTogglePreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            AppSegmentedToggle(
                options = listOf(
                    AppSegmentOption(id = "reports", label = "My Reports"),
                    AppSegmentOption(id = "claims", label = "My Claims")
                ),
                selectedId = "claims",
                onOptionSelected = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
