package com.belongi.mobile.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class BelongiExtendedColors(
    val brandSolidFill: Color,
    val onBrandSolidFill: Color,
    val tonalUtilityPill: Color,
    val onTonalUtilityPill: Color,
    val textMuted: Color,
    val heroCardContainer: Color,
    val heroCardBorder: Color,
    val heroRingTrack: Color,
    val heroSubtext: Color,
    val lostQuickCard: Color,
    val lostQuickBorder: Color,
    val lostQuickIconBg: Color,
    val onLostQuickCard: Color,
    val foundQuickCard: Color,
    val foundQuickBorder: Color,
    val foundQuickIconBg: Color,
    val onFoundQuickCard: Color
)

private val LightExtendedColors = BelongiExtendedColors(
    brandSolidFill = LightPrimary,
    onBrandSolidFill = LightOnPrimary,
    tonalUtilityPill = LightTonalUtilityPill,
    onTonalUtilityPill = LightOnTonalUtilityPill,
    textMuted = LightTextMuted,
    heroCardContainer = LightHeroCardContainer,
    heroCardBorder = LightHeroCardBorder,
    heroRingTrack = LightHeroRingTrack,
    heroSubtext = LightHeroSubtext,
    lostQuickCard = LightLostQuickCard,
    lostQuickBorder = LightLostQuickBorder,
    lostQuickIconBg = LightLostQuickIconBg,
    onLostQuickCard = LightOnLostQuickCard,
    foundQuickCard = LightFoundQuickCard,
    foundQuickBorder = LightFoundQuickBorder,
    foundQuickIconBg = LightFoundQuickIconBg,
    onFoundQuickCard = LightOnFoundQuickCard
)

private val DarkExtendedColors = BelongiExtendedColors(
    brandSolidFill = DarkBrandSolidFill,
    onBrandSolidFill = DarkOnBrandSolidFill,
    tonalUtilityPill = DarkTonalUtilityPill,
    onTonalUtilityPill = DarkOnTonalUtilityPill,
    textMuted = DarkTextMuted,
    heroCardContainer = DarkHeroCardContainer,
    heroCardBorder = DarkHeroCardBorder,
    heroRingTrack = DarkHeroRingTrack,
    heroSubtext = DarkHeroSubtext,
    lostQuickCard = DarkLostQuickCard,
    lostQuickBorder = DarkLostQuickBorder,
    lostQuickIconBg = DarkLostQuickIconBg,
    onLostQuickCard = DarkOnLostQuickCard,
    foundQuickCard = DarkFoundQuickCard,
    foundQuickBorder = DarkFoundQuickBorder,
    foundQuickIconBg = DarkFoundQuickIconBg,
    onFoundQuickCard = DarkOnFoundQuickCard
)

private val LocalBelongiExtendedColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    // Accent Teal is used for match rings, recovery CTAs, and FOUND / ANSWERED badges.
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    // Warm Amber is used for PENDING badges, verification states, and disclaimer banners.
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = LightOutlineVariant,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    scrim = LightScrim,
    // Material derives these from its own baseline when left out, which turns the
    // navigation bar and its selected pill lavender. Naming them keeps the palette cool blue.
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightBackground,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    scrim = DarkScrim,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceVariant
)

object BelongiTheme {
    val colors: BelongiExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalBelongiExtendedColors.current
}

// No dynamic colour: the design fixes the palette, and Android 12+ wallpaper colours would replace it.
@Composable
fun BelongiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalBelongiExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}
