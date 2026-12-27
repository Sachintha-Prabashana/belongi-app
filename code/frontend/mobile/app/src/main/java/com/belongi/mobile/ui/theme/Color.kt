package com.belongi.mobile.ui.theme

import androidx.compose.ui.graphics.Color

// The colour tokens derived from code/frontend/design/belongi-ui.pen (01 Light & 01B 60-30-10 Matte + Vibrant Dark).
// Nothing outside Theme.kt should read these directly - screens use MaterialTheme.colorScheme and BelongiTheme.colors.

// Light theme (01 · Brand & Design System)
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
val LightTextMuted = Color(0xFF9AAFC7)          // Placeholder / inactive nav tab
val LightTonalUtilityPill = Color(0xFFE8EFFB)   // Tonal secondary / segmented pill
val LightOnTonalUtilityPill = Color(0xFF1049AD)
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

// Light feature surfaces
val LightHeroCardContainer = Color(0xFF172B40)  // AI Match Banner dark navy hero card
val LightHeroCardBorder = Color(0xFF172B40)
val LightHeroRingTrack = Color(0xFF2C4A66)
val LightHeroSubtext = Color(0xFFA9BFD8)
val LightLostQuickCard = Color(0xFFFDEDED)
val LightLostQuickBorder = Color(0xFFF8DADA)
val LightLostQuickIconBg = Color(0xFFF8DADA)
val LightOnLostQuickCard = Color(0xFF172B40)
val LightFoundQuickCard = Color(0xFFE7F8F3)
val LightFoundQuickBorder = Color(0xFFCDF0E4)
val LightFoundQuickIconBg = Color(0xFFCDF0E4)
val LightOnFoundQuickCard = Color(0xFF172B40)

// Dark theme (01B · 60% Matte Surfaces + 30% Calm Utility + 10% Vibrant Brand Accents)
val DarkBrandSolidFill = Color(0xFF2F6FED)      // Vibrant Belongi Royal Blue CTA (4.55:1 w/ #FFFFFF)
val DarkOnBrandSolidFill = Color(0xFFFFFFFF)
val DarkPrimary = Color(0xFF76B0FF)             // Luminous Sky-Royal - links, focus rings, active nav (5.53:1+)
val DarkOnPrimary = Color(0xFF07162E)
val DarkPrimaryContainer = Color(0xFF253559)    // Deep Royal Wash - active nav pill and MATCHED badge
val DarkOnPrimaryContainer = Color(0xFFBED4FF)  // 8.2:1 AAA on #253559
val DarkSecondary = Color(0xFF1AD9A8)           // Vibrant AI & FOUND Teal (6.77:1+ on cards)
val DarkOnSecondary = Color(0xFF06251D)         // 9.1:1 AAA on #1AD9A8
val DarkSecondaryContainer = Color(0xFF1D3C38)  // Deep Teal Wash - FOUND and ANSWERED badges
val DarkOnSecondaryContainer = Color(0xFF7CF2D2) // 9.0:1 AAA on #1D3C38
val DarkTertiary = Color(0xFFF5B841)            // Vibrant PENDING Amber (6.94:1+ on cards)
val DarkOnTertiary = Color(0xFF261700)
val DarkTertiaryContainer = Color(0xFF423622)   // Deep Amber Wash - PENDING badges and disclaimer banners
val DarkOnTertiaryContainer = Color(0xFFFDE09B) // 9.6:1 AAA on #423622
val DarkBackground = Color(0xFF222431)          // 60% Velvety Matte Charcoal-Indigo canvas
val DarkSurface = Color(0xFF313443)             // Matte Elevated Slate - cards, inputs, bottom nav
val DarkTextPrimary = Color(0xFFF2F4F8)         // Soft anti-halation off-white (13.97:1 on canvas)
val DarkTextSecondary = Color(0xFFA6ACBE)       // Soft Slate metadata (6.79:1 on canvas)
val DarkTextMuted = Color(0xFF7D849B)           // Placeholders and inactive nav tabs
val DarkTonalUtilityPill = Color(0xFF6D7594)    // 30% Calm Matte Slate-Periwinkle utility/segmented pill (4.54:1)
val DarkOnTonalUtilityPill = Color(0xFFFFFFFF)
val DarkBorder = Color(0xFF41465C)              // Whisper-quiet matte hairline border
val DarkOutlineVariant = Color(0xFF363A4C)      // Subtle row divider
val DarkSurfaceVariant = Color(0xFF3D4155)      // Chips, icon boxes, photo placeholders
val DarkSurfaceContainerLow = Color(0xFF282B3A) // Recessed tracks and empty OTP slots
val DarkSurfaceContainerHigh = Color(0xFF383C4E) // Elevated sheets, dialogs, secondary icon buttons, RESOLVED
val DarkError = Color(0xFFF67272)               // Vibrant Coral-Crimson (4.55:1+ on cards)
val DarkOnError = Color(0xFF2B0608)
val DarkErrorContainer = Color(0xFF43262D)      // Deep Rose Wash - LOST badge, error banner, destructive button
val DarkOnErrorContainer = Color(0xFFFFB8B8)    // 8.7:1 AAA on #43262D
val DarkScrim = Color(0xFF12131B)

// Dark feature surfaces (Option 1 — Sleek Dark-Tinted + Vibrant Icons)
val DarkHeroCardContainer = Color(0xFF2A3352)   // AI Match Banner vibrant-tinted matte card
val DarkHeroCardBorder = Color(0xFF475A94)
val DarkHeroRingTrack = Color(0xFF202945)
val DarkHeroSubtext = Color(0xFFBED4FF)
val DarkLostQuickCard = Color(0xFF3D252C)       // Sleek dark-tinted Lost card + vibrant #F67272 icon
val DarkLostQuickBorder = Color(0xFF633540)
val DarkLostQuickIconBg = Color(0xFF522E38)
val DarkOnLostQuickCard = Color(0xFFF2F4F8)
val DarkFoundQuickCard = Color(0xFF1E3A36)      // Sleek dark-tinted Found card + vibrant #1AD9A8 icon
val DarkFoundQuickBorder = Color(0xFF2D5E57)
val DarkFoundQuickIconBg = Color(0xFF274F49)
val DarkOnFoundQuickCard = Color(0xFFF2F4F8)
