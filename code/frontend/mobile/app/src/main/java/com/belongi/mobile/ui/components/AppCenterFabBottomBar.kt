package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

/**
 * Feature-agnostic 5-slot Bottom Navigation Bar with an elevated 56dp center action FAB
 * overhanging 22dp above the 76dp bar, matching belongi-ui.pen [sb20q] (Light) & [dk00755] (Dark).
 */
@Composable
fun AppCenterFabBottomBar(
    leadingItems: List<AppBottomNavItem>,
    trailingItems: List<AppBottomNavItem>,
    fabIcon: Painter,
    fabContentDescription: String,
    onFabClick: () -> Unit,
    onItemSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val barContainerColor = if (isDark) colorScheme.surfaceContainerLow else colorScheme.surface
    val inactiveColor = BelongiTheme.colors.textMuted

    Box(modifier = modifier.fillMaxWidth()) {
        // 76dp docked bar offset 22dp below the top of the Box so the 56dp FAB overhangs cleanly
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 22.dp),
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
                        .height(76.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    leadingItems.forEach { item ->
                        ClientTabSlot(
                            item = item,
                            activeColor = colorScheme.primary,
                            inactiveColor = inactiveColor,
                            onClick = { onItemSelected(item.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Center spacer slot reserving space underneath the 56dp floating FAB
                    Spacer(modifier = Modifier.weight(1f))

                    trailingItems.forEach { item ->
                        ClientTabSlot(
                            item = item,
                            activeColor = colorScheme.primary,
                            inactiveColor = inactiveColor,
                            onClick = { onItemSelected(item.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Elevated 56dp circular center FAB (y = 0dp -> overhangs bar by 22dp)
        val fabShadowModifier = if (isDark) {
            Modifier
        } else {
            Modifier.shadow(
                elevation = 10.dp,
                shape = CircleShape,
                ambientColor = colorScheme.primary,
                spotColor = colorScheme.primary
            )
        }

        Surface(
            onClick = onFabClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(56.dp)
                .then(fabShadowModifier),
            shape = CircleShape,
            color = colorScheme.primary,
            contentColor = colorScheme.onPrimary
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = fabIcon,
                    contentDescription = fabContentDescription,
                    modifier = Modifier.size(26.dp),
                    tint = colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
private fun ClientTabSlot(
    item: AppBottomNavItem,
    activeColor: Color,
    inactiveColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (item.isSelected) activeColor else inactiveColor

    Column(
        modifier = modifier
            .height(76.dp)
            .clip(MaterialTheme.shapes.small)
            .semantics { selected = item.isSelected }
            .clickable(role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically)
    ) {
        Box {
            Icon(
                painter = item.icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = contentColor
            )
            if (!item.badgeText.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(8.dp)
                        .background(MaterialTheme.colorScheme.error, CircleShape)
                )
            }
        }
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (item.isSelected) FontWeight.SemiBold else FontWeight.Medium,
                letterSpacing = 0.sp
            ),
            color = contentColor,
            maxLines = 1
        )
    }
}

@Preview(name = "ClientTabBar — Light", showBackground = true, widthDp = 390)
@Preview(
    name = "ClientTabBar — Dark",
    showBackground = true,
    widthDp = 390,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AppCenterFabBottomBarPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            AppCenterFabBottomBar(
                leadingItems = listOf(
                    AppBottomNavItem("home", "Home", painterResource(R.drawable.ic_house), isSelected = true),
                    AppBottomNavItem("reports", "Reports", painterResource(R.drawable.ic_clipboard_list), isSelected = false)
                ),
                trailingItems = listOf(
                    AppBottomNavItem("chat", "Chat", painterResource(R.drawable.ic_message_circle), isSelected = false, badgeText = "1"),
                    AppBottomNavItem("profile", "Profile", painterResource(R.drawable.ic_user_round), isSelected = false)
                ),
                fabIcon = painterResource(R.drawable.ic_plus),
                fabContentDescription = "Report lost or found item",
                onFabClick = {},
                onItemSelected = {}
            )
        }
    }
}
