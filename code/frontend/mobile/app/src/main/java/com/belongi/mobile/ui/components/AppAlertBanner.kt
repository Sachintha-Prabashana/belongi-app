package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

enum class AppBannerVariant {
    ERROR,
    INFO,
    WARNING,
    SUCCESS,
    TRUST
}

/**
 * Form-level or screen-level alert, info, warning, success, and privacy/trust banner.
 * Note: field-level validation errors belong inline beneath AppTextField via errorMessage.
 */
@Composable
fun AppAlertBanner(
    message: String,
    modifier: Modifier = Modifier,
    variant: AppBannerVariant = AppBannerVariant.INFO,
    icon: Painter? = null
) {
    val colorScheme = MaterialTheme.colorScheme

    val containerColor = when (variant) {
        AppBannerVariant.ERROR -> colorScheme.errorContainer
        AppBannerVariant.INFO -> colorScheme.surfaceVariant
        AppBannerVariant.WARNING -> colorScheme.tertiaryContainer
        AppBannerVariant.SUCCESS -> colorScheme.secondaryContainer
        AppBannerVariant.TRUST -> colorScheme.surface
    }
    val border = when (variant) {
        AppBannerVariant.ERROR -> BorderStroke(1.dp, colorScheme.error.copy(alpha = 0.3f))
        AppBannerVariant.TRUST -> BorderStroke(1.dp, colorScheme.outline)
        else -> null
    }
    val iconTint = when (variant) {
        AppBannerVariant.ERROR -> colorScheme.error
        AppBannerVariant.INFO -> colorScheme.primary
        AppBannerVariant.WARNING -> colorScheme.onTertiaryContainer
        AppBannerVariant.SUCCESS -> colorScheme.onSecondaryContainer
        AppBannerVariant.TRUST -> colorScheme.secondary
    }
    val textColor = when (variant) {
        AppBannerVariant.ERROR -> colorScheme.onErrorContainer
        AppBannerVariant.INFO -> colorScheme.onSurface
        AppBannerVariant.WARNING -> colorScheme.onTertiaryContainer
        AppBannerVariant.SUCCESS -> colorScheme.onSecondaryContainer
        AppBannerVariant.TRUST -> colorScheme.onSurfaceVariant
    }
    val defaultIconRes = when (variant) {
        AppBannerVariant.ERROR -> R.drawable.ic_circle_alert
        AppBannerVariant.INFO -> R.drawable.ic_info
        AppBannerVariant.WARNING -> R.drawable.ic_info
        AppBannerVariant.SUCCESS -> R.drawable.ic_circle_check
        AppBannerVariant.TRUST -> R.drawable.ic_shield_check
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = containerColor,
        border = border
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                painter = icon ?: painterResource(defaultIconRes),
                contentDescription = null,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(16.dp),
                tint = iconTint
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = textColor
            )
        }
    }
}

@Preview(name = "AppAlertBanner — Light", showBackground = true)
@Preview(name = "AppAlertBanner — Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppAlertBannerPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppAlertBanner(
                    message = "We couldn't sign you in. Check your email and password and try again.",
                    variant = AppBannerVariant.ERROR
                )
                AppAlertBanner(
                    message = "The link expires in 30 minutes. Check your spam folder if it doesn't arrive.",
                    variant = AppBannerVariant.INFO
                )
                AppAlertBanner(
                    message = "Always verify ownership before handing over a valuable item.",
                    variant = AppBannerVariant.WARNING
                )
                AppAlertBanner(
                    message = "Your email has been verified successfully.",
                    variant = AppBannerVariant.SUCCESS
                )
                AppAlertBanner(
                    message = "Your details stay private. Chats are encrypted and contact info is hidden.",
                    variant = AppBannerVariant.TRUST
                )
            }
        }
    }
}
