package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

enum class AppHeroIconTone {
    PRIMARY,
    SUCCESS,
    ERROR
}

/**
 * Centered tinted circular icon badge used on Forgot Password, OTP Verification,
 * Reset Password, Auth Success, confirmation pages, and empty states.
 */
@Composable
fun AppHeroIcon(
    icon: Painter,
    modifier: Modifier = Modifier,
    tone: AppHeroIconTone = AppHeroIconTone.PRIMARY,
    containerSize: Dp = 84.dp,
    iconSize: Dp = 36.dp,
    contentDescription: String? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val backgroundColor = when (tone) {
        AppHeroIconTone.PRIMARY -> colorScheme.surfaceVariant
        AppHeroIconTone.SUCCESS -> colorScheme.secondaryContainer
        AppHeroIconTone.ERROR -> colorScheme.errorContainer
    }
    val iconColor = when (tone) {
        AppHeroIconTone.PRIMARY -> colorScheme.primary
        AppHeroIconTone.SUCCESS -> colorScheme.onSecondaryContainer
        AppHeroIconTone.ERROR -> colorScheme.error
    }

    Surface(
        modifier = modifier.size(containerSize),
        shape = CircleShape,
        color = backgroundColor
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(iconSize),
                tint = iconColor
            )
        }
    }
}

@Preview(name = "AppHeroIcon — Light", showBackground = true)
@Preview(name = "AppHeroIcon — Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppHeroIconPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppHeroIcon(
                    icon = painterResource(R.drawable.ic_key_round),
                    tone = AppHeroIconTone.PRIMARY
                )
                AppHeroIcon(
                    icon = painterResource(R.drawable.ic_circle_check),
                    tone = AppHeroIconTone.SUCCESS,
                    containerSize = 96.dp,
                    iconSize = 52.dp
                )
                AppHeroIcon(
                    icon = painterResource(R.drawable.ic_circle_alert),
                    tone = AppHeroIconTone.ERROR
                )
            }
        }
    }
}
