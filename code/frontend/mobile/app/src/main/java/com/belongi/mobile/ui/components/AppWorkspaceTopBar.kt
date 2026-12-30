package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

/**
 * Feature-agnostic workspace top bar supporting an optional leading icon (e.g. drawer menu),
 * title + optional pill badge, subtitle, and optional trailing action button with unread dot.
 */
@Composable
fun AppWorkspaceTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badgeText: String? = null,
    navigationIcon: Painter? = null,
    navigationContentDescription: String? = null,
    onNavigationClick: (() -> Unit)? = null,
    actionIcon: Painter? = null,
    actionContentDescription: String? = null,
    showActionUnreadDot: Boolean = false,
    onActionClick: (() -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val buttonContainer = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surface
    val buttonBorder = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colorScheme.background)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (navigationIcon != null && onNavigationClick != null) {
                Surface(
                    onClick = onNavigationClick,
                    modifier = Modifier.size(40.dp),
                    shape = MaterialTheme.shapes.small,
                    color = buttonContainer,
                    border = buttonBorder
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = navigationIcon,
                            contentDescription = navigationContentDescription,
                            modifier = Modifier.size(19.dp),
                            tint = colorScheme.onSurface
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!badgeText.isNullOrBlank()) {
                        AppStatusPill(text = badgeText)
                    }
                }
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (actionIcon != null) {
            Surface(
                onClick = { onActionClick?.invoke() },
                enabled = onActionClick != null,
                modifier = Modifier.size(40.dp),
                shape = MaterialTheme.shapes.small,
                color = buttonContainer,
                border = buttonBorder
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = actionIcon,
                        contentDescription = actionContentDescription,
                        modifier = Modifier.size(18.dp),
                        tint = colorScheme.onSurface
                    )
                    if (showActionUnreadDot) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 8.dp, end = 9.dp)
                                .size(7.dp)
                                .background(colorScheme.error, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "AppWorkspaceTopBar — Light", showBackground = true)
@Preview(name = "AppWorkspaceTopBar — Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppWorkspaceTopBarPreview() {
    BelongiTheme {
        AppWorkspaceTopBar(
            title = "Console",
            subtitle = "Live platform overview",
            badgeText = "ADMIN",
            navigationIcon = painterResource(R.drawable.ic_menu),
            navigationContentDescription = "Open menu",
            onNavigationClick = {},
            actionIcon = painterResource(R.drawable.ic_bell),
            showActionUnreadDot = true
        )
    }
}
