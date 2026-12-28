package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

@Immutable
data class AppBottomNavItem(
    val id: String,
    val label: String,
    val icon: Painter,
    val isSelected: Boolean,
    val badgeText: String? = null
)

/**
 * Generic Material 3 Bottom Navigation Bar shared across Belongi workspaces.
 * Dark mode uses surfaceContainerLow (#1B1D1F) without a top border;
 * Light mode uses surface (#FFFFFF) with a 1dp outline top divider.
 */
@Composable
fun AppBottomNavBar(
    items: List<AppBottomNavItem>,
    onItemSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val barContainerColor = if (isDark) colorScheme.surfaceContainerLow else colorScheme.surface
    val inactiveColor = BelongiTheme.colors.textMuted

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = barContainerColor
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (!isDark) {
                HorizontalDivider(thickness = 1.dp, color = colorScheme.outline)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val iconTint = when {
                        item.isSelected && isDark -> colorScheme.onPrimaryContainer
                        item.isSelected -> colorScheme.primary
                        else -> inactiveColor
                    }
                    val labelColor = if (item.isSelected) colorScheme.primary else inactiveColor

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(MaterialTheme.shapes.small)
                            .semantics { selected = item.isSelected }
                            .clickable(
                                role = Role.Tab,
                                onClick = { onItemSelected(item.id) }
                            )
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .height(30.dp)
                                .clip(CircleShape)
                                .background(
                                    if (item.isSelected) colorScheme.primaryContainer else Color.Transparent
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    painter = item.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = iconTint
                                )
                                if (!item.badgeText.isNullOrBlank() && !item.isSelected) {
                                    Text(
                                        text = item.badgeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colorScheme.tertiary
                                    )
                                }
                            }
                        }

                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = if (item.isSelected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = labelColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "AppBottomNavBar — Light", showBackground = true)
@Preview(name = "AppBottomNavBar — Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppBottomNavBarPreview() {
    BelongiTheme {
        AppBottomNavBar(
            items = listOf(
                AppBottomNavItem("overview", "Overview", painterResource(R.drawable.ic_layout_dashboard), true),
                AppBottomNavItem("categories", "Categories", painterResource(R.drawable.ic_folder_tree), false),
                AppBottomNavItem("items", "Items", painterResource(R.drawable.ic_package_search), false),
                AppBottomNavItem("claims", "Claims", painterResource(R.drawable.ic_shield_check), false, badgeText = "7")
            ),
            onItemSelected = {}
        )
    }
}
