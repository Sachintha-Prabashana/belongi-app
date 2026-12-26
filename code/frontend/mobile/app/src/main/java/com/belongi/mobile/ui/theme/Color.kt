package com.belongi.mobile.ui.theme

import androidx.compose.ui.graphics.Color

// The colour tokens derived from code/frontend/design/belongi-ui.pen.
// Nothing outside Theme.kt should read these directly - screens use MaterialTheme.colorScheme.

// Light theme
val LightPrimary = Color(0xFF1049AD)            // Royal Blue
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFE8EFFB)   // Soft Blue Wash - active nav pill and MATCHED badge
val LightOnPrimaryContainer = Color(0xFF1049AD)
val LightSecondary = Color(0xFF16C9A0)          // Accent Teal - match ring, FOUND dot, recovery CTAs
val LightOnSecondary = Color(0xFF062821)        // Deep Teal-Navy (WCAG AAA on #16C9A0)
val LightSecondaryContainer = Color(0xFFE7F8F3) // Success Tint - FOUND and ANSWERED badges
val LightOnSecondaryContainer = Color(0xFF0B8F71)
val LightTertiary = Color(0xFFE8A33D)           // Warm Amber - PENDING dot and warning markers
val LightOnTertiary = Color(0xFF2B1A00)
val LightTertiaryContainer = Color(0xFFFFF4E3)  // Amber Wash - PENDING badges and disclaimer banners
val LightOnTertiaryContainer = Color(0xFFA76C13)
val LightBackground = Color(0xFFF5F8FC)         // Cool Off-White canvas
val LightSurface = Color(0xFFFFFFFF)            // White - cards, inputs, bottom nav
val LightTextPrimary = Color(0xFF172B40)        // Dark Navy
val LightTextSecondary = Color(0xFF718096)      // Muted Slate
val LightBorder = Color(0xFFE2EAF2)             // Soft Blue-Grey border
val LightOutlineVariant = Color(0xFFEFF4FA)     // Subtle row divider
val LightSurfaceVariant = Color(0xFFEAF3F8)     // Ice Blue - chips, icon boxes, photo placeholders
val LightSurfaceContainerLow = Color(0xFFF6FAFE)
val LightSurfaceContainerHigh = Color(0xFFEDF1F6) // RESOLVED badge backing and elevated trays
val LightError = Color(0xFFE05252)              // Error Red - LOST dot and destructive actions
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFDEDED)     // Soft Red Wash - LOST badge and delete button backing
val LightOnErrorContainer = Color(0xFFC4403C)
val LightScrim = Color(0xFF0F2135)              // Sheet and dialog overlay

// Dark theme (engineered from Belongi Dark Navy #172B40; no dark frames exist in belongi-ui.pen yet)
val DarkPrimary = Color(0xFF8FB6EE)             // Soft Royal Blue (matches launcher icon heart tint)
val DarkOnPrimary = Color(0xFF0B1623)
val DarkPrimaryContainer = Color(0xFF17376E)    // Deep Royal Wash - active nav pill and MATCHED badge
val DarkOnPrimaryContainer = Color(0xFFD9E7F7)
val DarkSecondary = Color(0xFF3BDDBA)           // Lifted Teal
val DarkOnSecondary = Color(0xFF0B1623)
val DarkSecondaryContainer = Color(0xFF0E3A32)  // Deep Teal Wash - FOUND and ANSWERED badges
val DarkOnSecondaryContainer = Color(0xFF9AEBD7)
val DarkTertiary = Color(0xFFF5C469)            // Soft Amber - PENDING dot and warning markers
val DarkOnTertiary = Color(0xFF0B1623)
val DarkTertiaryContainer = Color(0xFF3D2E14)   // Deep Amber Wash - PENDING badges and disclaimer banners
val DarkOnTertiaryContainer = Color(0xFFF5C469)
val DarkBackground = Color(0xFF0B1623)          // Deep Navy
val DarkSurface = Color(0xFF111F30)             // Elevated Navy - cards, inputs, bottom nav
val DarkTextPrimary = Color(0xFFE6EEF7)         // Off White
val DarkTextSecondary = Color(0xFF8FA8C0)       // Cool Slate
val DarkBorder = Color(0xFF2B4159)              // Muted Navy border
val DarkOutlineVariant = Color(0xFF1E3247)      // Subtle row divider
val DarkSurfaceVariant = Color(0xFF1B2D42)      // Elevated trays, chips, photo placeholders
val DarkSurfaceContainerLow = Color(0xFF0E1B2A)
val DarkSurfaceContainerHigh = Color(0xFF223244) // RESOLVED badge backing and elevated cards
val DarkError = Color(0xFFF28B82)               // Soft Coral
val DarkOnError = Color(0xFF0B1623)
val DarkErrorContainer = Color(0xFF4A1E22)      // Deep Red Wash - LOST badge and delete button backing
val DarkOnErrorContainer = Color(0xFFFFCCCA)
val DarkScrim = Color(0xFF040A12)
