package com.belongi.mobile.ui.layout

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.belongi.mobile.R
import com.belongi.mobile.ui.components.AppBrandRow
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppStatusPill
import com.belongi.mobile.ui.theme.BelongiTheme

@Immutable
data class AppNavEntry(
    val id: String,
    val label: String,
    val icon: Painter,
    val isSelected: Boolean,
    val badgeText: String? = null,
    val isUrgentBadge: Boolean = false
)

@Immutable
data class AppNavSection(
    val title: String? = null,
    val items: List<AppNavEntry>
)

/**
 * 80dp collapsed NavigationRail for MEDIUM (600..839dp) screens matching belongi-ui.pen tb0967.
 */
@Composable
fun AppNavigationRail(
    items: List<AppNavEntry>,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    topActionIcon: Painter? = null,
    topActionContentDescription: String? = null,
    isTopActionPrimary: Boolean = true,
    onTopActionClick: (() -> Unit)? = null,
    footerInitials: String? = null,
    onFooterClick: (() -> Unit)? = null
) {
    val cs = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val containerColor = if (isDark) cs.surfaceContainerLow else cs.surface

    Row(modifier = modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(80.dp)
                .fillMaxHeight()
                .background(containerColor)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (topActionIcon != null && onTopActionClick != null) {
                Surface(
                    onClick = onTopActionClick,
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isTopActionPrimary) cs.primary else cs.surfaceVariant
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = topActionIcon,
                            contentDescription = topActionContentDescription,
                            modifier = Modifier.size(22.dp),
                            tint = if (isTopActionPrimary) cs.onPrimary else cs.onSurface
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items.forEach { item ->
                    val pillColor = if (item.isSelected) cs.primaryContainer else Color.Transparent
                    val tint = if (item.isSelected) cs.onPrimaryContainer else cs.onSurfaceVariant

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(role = Role.Tab, onClick = { onItemClick(item.id) })
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .height(34.dp)
                                .clip(RoundedCornerShape(17.dp))
                                .background(pillColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = item.icon,
                                contentDescription = item.label,
                                modifier = Modifier.size(20.dp),
                                tint = tint
                            )
                            if (!item.badgeText.isNullOrBlank()) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 3.dp, end = 8.dp)
                                        .size(8.dp)
                                        .background(
                                            if (item.isUrgentBadge) cs.tertiary else cs.primary,
                                            CircleShape
                                        )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (item.isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 10.sp
                            ),
                            color = if (item.isSelected) cs.onBackground else cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (!footerInitials.isNullOrBlank()) {
                Surface(
                    onClick = { onFooterClick?.invoke() },
                    enabled = onFooterClick != null,
                    modifier = Modifier.size(38.dp),
                    shape = CircleShape,
                    color = cs.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = footerInitials,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = cs.onPrimaryContainer
                        )
                    }
                }
            }
        }

        VerticalDivider(thickness = 1.dp, color = cs.outlineVariant)
    }
}

/**
 * Persistent left sidebar for EXPANDED (>= 840dp) screens matching belongi-ui.pen tb0076 / ad01148.
 */
@Composable
fun AppPermanentSidebar(
    sections: List<AppNavSection>,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    sidebarWidth: Dp = 248.dp,
    headerBadgeText: String? = null,
    primaryActionLabel: String? = null,
    primaryActionIcon: Painter? = null,
    onPrimaryActionClick: (() -> Unit)? = null,
    identityInitials: String? = null,
    identityName: String? = null,
    identitySubtitle: String? = null,
    footerInitials: String? = null,
    footerName: String? = null,
    footerSubtitle: String? = null,
    onFooterIdentityClick: (() -> Unit)? = null,
    footerActionLabel: String? = null,
    footerActionIcon: Painter? = null,
    onFooterActionClick: (() -> Unit)? = null
) {
    val cs = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val containerColor = if (isDark) cs.surfaceContainerLow else cs.surface

    Row(modifier = modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(sidebarWidth)
                .fillMaxHeight()
                .background(containerColor)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 16.dp)
        ) {
            // Brand Lockup Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppBrandRow(markSize = 28.dp)
                if (!headerBadgeText.isNullOrBlank()) {
                    AppStatusPill(text = headerBadgeText)
                }
            }

            if (primaryActionLabel != null && onPrimaryActionClick != null) {
                Spacer(modifier = Modifier.height(16.dp))
                AppButton(
                    text = primaryActionLabel,
                    onClick = onPrimaryActionClick,
                    leadingIcon = primaryActionIcon,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!identityName.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                SidebarIdentityCard(
                    initials = identityInitials.orEmpty(),
                    name = identityName,
                    subtitle = identitySubtitle,
                    border = if (isDark) null else BorderStroke(1.dp, cs.outline),
                    containerColor = if (isDark) cs.surface else cs.surfaceContainerLow
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Scrollable Nav Sections
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                sections.forEach { section ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (!section.title.isNullOrBlank()) {
                            Text(
                                text = section.title,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.8.sp
                                ),
                                color = cs.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                            )
                        }
                        section.items.forEach { item ->
                            SidebarNavItemRow(
                                item = item,
                                onClick = { onItemClick(item.id) }
                            )
                        }
                    }
                }
            }

            // Optional Footer Identity (User Shell tb0076)
            if (!footerName.isNullOrBlank()) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = cs.outlineVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
                SidebarIdentityCard(
                    initials = footerInitials.orEmpty(),
                    name = footerName,
                    subtitle = footerSubtitle,
                    border = null,
                    containerColor = Color.Transparent,
                    onClick = onFooterIdentityClick
                )
            }

            // Optional Footer Action (Admin Sign out ad01148)
            if (footerActionLabel != null && onFooterActionClick != null) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = cs.outlineVariant,
                    modifier = Modifier.padding(vertical = 10.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button, onClick = onFooterActionClick)
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (footerActionIcon != null) {
                        Icon(
                            painter = footerActionIcon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = cs.error
                        )
                    }
                    Text(
                        text = footerActionLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = cs.error,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        VerticalDivider(thickness = 1.dp, color = cs.outlineVariant)
    }
}

@Composable
private fun SidebarNavItemRow(
    item: AppNavEntry,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val bgColor = if (item.isSelected) cs.primaryContainer else Color.Transparent
    val fgColor = if (item.isSelected) cs.onPrimaryContainer else cs.onSurfaceVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = item.icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = fgColor
        )
        Text(
            text = item.label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (item.isSelected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (item.isSelected) cs.onPrimaryContainer else cs.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!item.badgeText.isNullOrBlank()) {
            val badgeBg = when {
                item.isUrgentBadge -> cs.tertiaryContainer
                item.isSelected -> cs.surface
                else -> cs.surfaceVariant
            }
            val badgeFg = when {
                item.isUrgentBadge -> cs.onTertiaryContainer
                else -> cs.onSurfaceVariant
            }
            Surface(shape = CircleShape, color = badgeBg) {
                Text(
                    text = item.badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = badgeFg,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun SidebarIdentityCard(
    initials: String,
    name: String,
    subtitle: String?,
    border: BorderStroke?,
    containerColor: Color,
    onClick: (() -> Unit)? = null
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = border,
        modifier = Modifier
            .fillMaxWidth()
            .let { mod ->
                if (onClick != null) {
                    mod.clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button, onClick = onClick)
                } else {
                    mod
                }
            }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(cs.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = cs.onPrimaryContainer
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Preview(name = "PermanentSidebar — Light", showBackground = true, heightDp = 820)
@Preview(
    name = "PermanentSidebar — Dark",
    showBackground = true,
    heightDp = 820,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AppPermanentSidebarPreview() {
    BelongiTheme {
        AppPermanentSidebar(
            primaryActionLabel = "Create report",
            primaryActionIcon = painterResource(R.drawable.ic_plus),
            onPrimaryActionClick = {},
            sections = listOf(
                AppNavSection(
                    title = "WORKSPACE",
                    items = listOf(
                        AppNavEntry("home", "Home", painterResource(R.drawable.ic_house), true),
                        AppNavEntry("explore", "Explore", painterResource(R.drawable.ic_search), false),
                        AppNavEntry("reports", "Activity", painterResource(R.drawable.ic_clipboard_list), false, "2"),
                        AppNavEntry("chat", "Chat", painterResource(R.drawable.ic_message_circle), false),
                        AppNavEntry("profile", "Profile", painterResource(R.drawable.ic_user_round), false)
                    )
                )
            ),
            onItemClick = {},
            footerInitials = "SP",
            footerName = "Sachin Prabash",
            footerSubtitle = "sachin@belongi.app"
        )
    }
}
