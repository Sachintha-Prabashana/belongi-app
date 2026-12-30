package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

/**
 * Reusable centered empty / no-results block shared across Explore, My Reports, and Home.
 */
@Composable
fun AppEmptyState(
    icon: Painter,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    primaryActionLabel: String? = null,
    primaryActionIcon: Painter? = null,
    onPrimaryActionClick: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryActionClick: (() -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = colorScheme.onPrimaryContainer
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        if (!primaryActionLabel.isNullOrBlank() && onPrimaryActionClick != null) {
            Spacer(modifier = Modifier.height(18.dp))
            AppButton(
                text = primaryActionLabel,
                onClick = onPrimaryActionClick,
                leadingIcon = primaryActionIcon
            )
        }

        if (!secondaryActionLabel.isNullOrBlank() && onSecondaryActionClick != null) {
            Spacer(modifier = Modifier.height(10.dp))
            AppButton(
                text = secondaryActionLabel,
                onClick = onSecondaryActionClick,
                variant = AppButtonVariant.SECONDARY
            )
        }
    }
}

@Preview(name = "AppEmptyState — Light", showBackground = true, widthDp = 390)
@Preview(
    name = "AppEmptyState — Dark",
    showBackground = true,
    widthDp = 390,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AppEmptyStatePreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            AppEmptyState(
                icon = painterResource(R.drawable.ic_clipboard_list),
                title = "No reports yet",
                subtitle = "When you report a lost or found item it appears here.",
                primaryActionLabel = "Report an item",
                primaryActionIcon = painterResource(R.drawable.ic_plus),
                onPrimaryActionClick = {}
            )
        }
    }
}
