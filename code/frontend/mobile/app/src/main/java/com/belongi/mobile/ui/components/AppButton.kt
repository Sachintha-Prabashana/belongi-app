package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

enum class AppButtonVariant {
    PRIMARY,
    SECONDARY,
    ACCENT,
    DESTRUCTIVE,
    GHOST
}

/**
 * Unified Belongi button covering Primary, Secondary, Accent (teal), Destructive, and Ghost
 * styles, with optional leading icon and loading indicator.
 */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: AppButtonVariant = AppButtonVariant.PRIMARY,
    leadingIcon: Painter? = null,
    leadingIconTint: Color? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = BelongiTheme.colors
    val interactive = enabled && !isLoading

    val containerColor = when (variant) {
        AppButtonVariant.PRIMARY -> extendedColors.brandSolidFill
        AppButtonVariant.SECONDARY -> colorScheme.surface
        AppButtonVariant.ACCENT -> colorScheme.secondary
        AppButtonVariant.DESTRUCTIVE -> colorScheme.errorContainer
        AppButtonVariant.GHOST -> Color.Transparent
    }
    val contentColor = when (variant) {
        AppButtonVariant.PRIMARY -> extendedColors.onBrandSolidFill
        AppButtonVariant.SECONDARY -> colorScheme.primary
        AppButtonVariant.ACCENT -> colorScheme.onSecondary
        AppButtonVariant.DESTRUCTIVE -> colorScheme.error
        AppButtonVariant.GHOST -> colorScheme.primary
    }
    val border = when {
        !enabled -> null
        variant == AppButtonVariant.SECONDARY -> BorderStroke(1.dp, colorScheme.outline)
        variant == AppButtonVariant.DESTRUCTIVE -> BorderStroke(1.dp, colorScheme.error.copy(alpha = 0.35f))
        else -> null
    }
    val disabledContainerColor = if (variant == AppButtonVariant.GHOST) {
        Color.Transparent
    } else {
        colorScheme.surfaceContainerHigh
    }
    val disabledContentColor = colorScheme.onSurfaceVariant.copy(alpha = 0.6f)

    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        enabled = interactive,
        shape = MaterialTheme.shapes.medium,
        border = border,
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            disabledElevation = 0.dp
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = if (isLoading) containerColor else disabledContainerColor,
            disabledContentColor = if (isLoading) contentColor else disabledContentColor
        ),
        contentPadding = PaddingValues(horizontal = 18.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = contentColor,
                strokeWidth = 2.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingIcon != null) {
                    Icon(
                        painter = leadingIcon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = leadingIconTint ?: if (interactive) contentColor else disabledContentColor
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Circular bordered icon button (40dp visual, 48dp touch target) used for back navigation
 * and top-bar / detail actions.
 */
@Composable
fun AppCircularIconButton(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(48.dp),
        shape = CircleShape,
        color = Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = icon,
                        contentDescription = contentDescription,
                        modifier = Modifier.size(20.dp),
                        tint = tint
                    )
                }
            }
        }
    }
}

@Preview(name = "AppButton — Light", showBackground = true)
@Preview(name = "AppButton — Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppButtonPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppButton(
                    text = "Sign in",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = painterResource(R.drawable.ic_log_in)
                )
                AppButton(
                    text = "Continue with Google",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                    variant = AppButtonVariant.SECONDARY,
                    leadingIcon = painterResource(R.drawable.ic_google),
                    leadingIconTint = Color.Unspecified
                )
                AppButton(
                    text = "Complete your profile",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                    variant = AppButtonVariant.SECONDARY
                )
                AppButton(
                    text = "Contact owner",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                    variant = AppButtonVariant.ACCENT,
                    leadingIcon = painterResource(R.drawable.ic_shield_check)
                )
                AppButton(
                    text = "Delete report",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                    variant = AppButtonVariant.DESTRUCTIVE
                )
                AppButton(
                    text = "Back to sign in",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                    variant = AppButtonVariant.GHOST
                )
                AppButton(
                    text = "Signing in...",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                    isLoading = true
                )
                AppButton(
                    text = "Disabled",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false
                )
            }
        }
    }
}
