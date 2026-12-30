package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

@Immutable
data class AppDrawerItem(
    val id: String,
    val label: String,
    val icon: Painter,
    val isSelected: Boolean = false,
    val badgeText: String? = null,
    val isUrgentBadge: Boolean = false
)

@Immutable
data class AppDrawerSection(
    val title: String,
    val items: List<AppDrawerItem>
)

/**
 * Feature-agnostic 288dp Modal Navigation Drawer sheet matching belongi-ui.pen sidebar patterns.
 */
@Composable
fun AppNavigationDrawer(
    profileInitials: String,
    profileName: String,
    profileSubtitle: String,
    sections: List<AppDrawerSection>,
    footerActionLabel: String,
    footerActionIcon: Painter,
    onItemClick: (String) -> Unit,
    onFooterActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    headerBadgeText: String? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val drawerContainerColor = if (isDark) colorScheme.surfaceContainerLow else colorScheme.surface

    ModalDrawerSheet(
        modifier = modifier.width(288.dp),
        drawerContainerColor = drawerContainerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppBrandRow(markSize = 28.dp)
                if (!headerBadgeText.isNullOrBlank()) {
                    AppStatusPill(text = headerBadgeText)
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = if (isDark) colorScheme.surface else colorScheme.background,
                border = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = profileInitials,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = colorScheme.onPrimaryContainer
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profileName,
                            style = MaterialTheme.typography.titleSmall,
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = profileSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            sections.forEach { section ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = section.title,
                        modifier = Modifier.padding(horizontal = 8.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = BelongiTheme.colors.textMuted
                    )
                    section.items.forEach { item ->
                        DrawerItemRow(
                            item = item,
                            onClick = { onItemClick(item.id) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(colorScheme.errorContainer)
                    .clickable(role = Role.Button, onClick = onFooterActionClick)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = footerActionIcon,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                    tint = colorScheme.onErrorContainer
                )
                Text(
                    text = footerActionLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
private fun DrawerItemRow(
    item: AppDrawerItem,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val rowBg = if (item.isSelected) colorScheme.primaryContainer else Color.Transparent
    val contentColor = if (item.isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurface
    val iconColor = if (item.isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(MaterialTheme.shapes.small)
            .background(rowBg)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = item.icon,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
                tint = iconColor
            )
            Text(
                text = item.label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (item.isSelected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (!item.badgeText.isNullOrBlank()) {
            AppStatusPill(
                text = item.badgeText,
                containerColor = if (item.isUrgentBadge) colorScheme.tertiaryContainer else colorScheme.surfaceContainerHigh,
                contentColor = if (item.isUrgentBadge) colorScheme.onTertiaryContainer else colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(name = "AppNavigationDrawer — Light", showBackground = true)
@Preview(name = "AppNavigationDrawer — Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppNavigationDrawerPreview() {
    BelongiTheme {
        AppNavigationDrawer(
            profileInitials = "BA",
            profileName = "Belongi Admin",
            profileSubtitle = "admin@belongi.com",
            headerBadgeText = "ADMIN",
            sections = listOf(
                AppDrawerSection(
                    title = "OPERATIONS",
                    items = listOf(
                        AppDrawerItem("overview", "Overview", painterResource(R.drawable.ic_layout_dashboard), isSelected = true),
                        AppDrawerItem("categories", "Categories", painterResource(R.drawable.ic_folder_tree), badgeText = "12")
                    )
                )
            ),
            footerActionLabel = "Sign out",
            footerActionIcon = painterResource(R.drawable.ic_log_out),
            onItemClick = {},
            onFooterActionClick = {}
        )
    }
}
