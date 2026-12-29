package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

/**
 * Single unified 60dp client top header with built-in statusBarsPadding() and 20dp horizontal
 * insets matching belongi-ui.pen. Supports flexible leading, title/subtitle, and trailing slots
 * so Home, top-level tabs, and inner back-navigated screens share one consistent baseline.
 */
@Composable
fun AppTopBar(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colorScheme.background)
            .statusBarsPadding()
            .height(60.dp)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when {
                leadingContent != null -> {
                    leadingContent()
                    if (!title.isNullOrBlank()) {
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                }

                onBackClick != null -> {
                    AppCircularIconButton(
                        icon = painterResource(R.drawable.ic_arrow_left),
                        contentDescription = stringResource(R.string.cd_navigate_back),
                        onClick = onBackClick
                    )
                    if (!title.isNullOrBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }
            }

            if (!title.isNullOrBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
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
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            content = actions
        )
    }
}

@Preview(name = "AppTopBar Variants — Light", showBackground = true, widthDp = 390)
@Preview(
    name = "AppTopBar Variants — Dark",
    showBackground = true,
    widthDp = 390,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AppTopBarPreview() {
    BelongiTheme {
        val colorScheme = MaterialTheme.colorScheme
        val isDark = isSystemInDarkTheme()
        Surface(color = colorScheme.background) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppTopBar(
                    leadingContent = { AppBrandRow(markSize = 26.dp) },
                    actions = {
                        Surface(
                            modifier = Modifier.size(38.dp),
                            shape = CircleShape,
                            color = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surface,
                            border = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_bell),
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp),
                                    tint = colorScheme.onSurface
                                )
                            }
                        }
                    }
                )
                AppTopBar(
                    title = "My reports",
                    subtitle = "Track your lost, found & resolved items"
                )
                AppTopBar(
                    title = "Forgot password",
                    onBackClick = {}
                )
            }
        }
    }
}
