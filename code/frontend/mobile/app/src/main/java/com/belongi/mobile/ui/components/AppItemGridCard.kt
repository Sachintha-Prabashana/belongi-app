package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

/**
 * Feature-agnostic 2-column grid item card matching belongi-ui.pen (Home Recently Found & Explore Grid).
 */
@Composable
fun AppItemGridCard(
    title: String,
    locationLabel: String,
    timeLabel: String,
    badgeText: String,
    badgeContainerColor: Color,
    badgeContentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    thumbnailModel: Any? = null,
    imageCount: Int = 0
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val border = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colorScheme.surface,
        border = border
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
            ) {
                AppRemoteImage(
                    model = thumbnailModel,
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    fallbackIconSize = 34.dp
                )

                AppStatusPill(
                    text = badgeText,
                    containerColor = badgeContainerColor,
                    contentColor = badgeContentColor,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                )

                if (imageCount > 1) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp),
                        shape = CircleShape,
                        color = colorScheme.scrim.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_camera),
                                contentDescription = null,
                                modifier = Modifier.size(11.dp),
                                tint = colorScheme.onPrimary
                            )
                            Text(
                                text = stringResource(R.string.item_photo_count_badge, imageCount),
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onPrimary
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_map_pin),
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = locationLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = BelongiTheme.colors.textMuted,
                    maxLines = 1
                )
            }
        }
    }
}

@Preview(name = "AppItemGridCard — Light", showBackground = true, widthDp = 200)
@Preview(
    name = "AppItemGridCard — Dark",
    showBackground = true,
    widthDp = 200,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AppItemGridCardPreview() {
    BelongiTheme {
        val cs = MaterialTheme.colorScheme
        Surface(color = cs.background) {
            AppItemGridCard(
                title = "Black leather wallet",
                locationLabel = "Colombo 07",
                timeLabel = "2 hr ago",
                badgeText = "FOUND",
                badgeContainerColor = cs.secondaryContainer,
                badgeContentColor = cs.onSecondaryContainer,
                imageCount = 3,
                onClick = {},
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
