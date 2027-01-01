package com.belongi.mobile.ui.layout

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Canonical Material 3 width breakpoints for responsive Belongi layouts.
 * - Compact: < 600dp (phones)
 * - Medium: 600..839dp (portrait tablets, foldables)
 * - Expanded: >= 840dp (landscape tablets, desktop windows)
 */
enum class AppWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED
}

@Immutable
data class AppWindowSize(
    val widthClass: AppWidthClass,
    val maxWidth: Dp,
    val maxHeight: Dp
) {
    val isCompact: Boolean get() = widthClass == AppWidthClass.COMPACT
    val isMedium: Boolean get() = widthClass == AppWidthClass.MEDIUM
    val isExpanded: Boolean get() = widthClass == AppWidthClass.EXPANDED
    val isTabletOrLarger: Boolean get() = widthClass != AppWidthClass.COMPACT
}

val LocalAppWindowSize = compositionLocalOf {
    AppWindowSize(
        widthClass = AppWidthClass.COMPACT,
        maxWidth = 390.dp,
        maxHeight = 844.dp
    )
}

/**
 * Computes [AppWindowSize] from live root constraints (supports rotation, split-screen,
 * foldables, and multi-device @Preview annotations) with zero extra dependencies.
 */
@Composable
fun ProvideAppWindowSize(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val widthClass = when {
            maxWidth < 600.dp -> AppWidthClass.COMPACT
            maxWidth < 840.dp -> AppWidthClass.MEDIUM
            else -> AppWidthClass.EXPANDED
        }
        val size = AppWindowSize(
            widthClass = widthClass,
            maxWidth = maxWidth,
            maxHeight = maxHeight
        )
        CompositionLocalProvider(LocalAppWindowSize provides size, content = content)
    }
}
