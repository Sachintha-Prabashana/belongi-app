package com.belongi.mobile.ui.theme

import androidx.compose.ui.graphics.Color

// Finalized colour tokens derived from code/frontend/design/belongi-ui.pen:
//   - 01 · Brand & Design System (Light)
//   - 01B · Dark Theme Palette & Tokens (Neutral Matte Charcoal + Primary Aqua)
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

// Dark theme (01B · Neutral Matte Charcoal + Tonal Elevation + Primary Aqua #36D6C5)
val DarkPrimary = Color(0xFF36D6C5)             // Primary Aqua CTA, links, focus rings, active nav
val DarkOnPrimary = Color(0xFF06211F)           // Deep obsidian-teal ink (9.30:1 AAA on #36D6C5)
val DarkPrimaryContainer = Color(0xFF16302E)    // Deep Aqua Wash - active nav pill and MATCHED badge
val DarkOnPrimaryContainer = Color(0xFF8CEFE4)  // 10.41:1 AAA on #16302E
val DarkSecondary = Color(0xFF5BD68E)           // Softened Found Emerald (8.62:1 on card)
val DarkOnSecondary = Color(0xFF062613)
val DarkSecondaryContainer = Color(0xFF18291F)  // Deep Found Wash - FOUND and ANSWERED badges
val DarkOnSecondaryContainer = Color(0xFFA6EBC2) // 11.11:1 AAA on #18291F
val DarkTertiary = Color(0xFFE9B957)            // Softened Pending Amber (8.69:1 on card)
val DarkOnTertiary = Color(0xFF281A00)
val DarkTertiaryContainer = Color(0xFF2E2717)   // Deep Amber Wash - PENDING badges and disclaimers
val DarkOnTertiaryContainer = Color(0xFFF3D99A) // 10.72:1 AAA on #2E2717
val DarkBackground = Color(0xFF151718)          // Neutral matte charcoal canvas
val DarkSurface = Color(0xFF202325)             // Default container - cards, list rows
val DarkTextPrimary = Color(0xFFE8EAEB)         // Soft pearl off-white (14.90:1 on canvas)
val DarkTextSecondary = Color(0xFFA0A6AB)       // Secondary metadata (7.31:1 on canvas)
val DarkTextMuted = Color(0xFF71787E)           // Placeholders and inactive nav tabs
val DarkTonalUtilityPill = Color(0xFF272A2D)    // Calm neutral tonal utility surface
val DarkOnTonalUtilityPill = Color(0xFFE8EAEB)
val DarkBorder = Color(0xFF33373A)              // Hairline border (inputs and outlined buttons only)
val DarkOutlineVariant = Color(0xFF25282A)      // Subtle list divider
val DarkSurfaceVariant = Color(0xFF272A2D)      // Chips, icon boxes, photo placeholders
val DarkSurfaceContainerLow = Color(0xFF1B1D1F) // Bottom navigation and recessed bars
val DarkSurfaceContainerHigh = Color(0xFF272A2D) // Inputs, chips, bottom sheets
val DarkSurfaceContainerHighest = Color(0xFF2F3336) // Dialogs, menus, pressed states, selected chips
val DarkError = Color(0xFFF07A7A)               // Softened Lost Coral (5.85:1 on card)
val DarkOnError = Color(0xFF2C0709)
val DarkErrorContainer = Color(0xFF33201F)      // Deep Rose Wash - LOST badge, error banner
val DarkOnErrorContainer = Color(0xFFF9B9B6)    // 9.25:1 AAA on #33201F
val DarkScrim = Color(0xFF000000)

// Dark feature surfaces (Neutral Matte Cards + Colored Icon Discs + Subtle Aqua Edge Glow)
val DarkHeroCardContainer = Color(0xFF202325)
val DarkHeroCardBorder = Color(0x4036D6C5)
val DarkHeroRingTrack = Color(0xFF2F3336)
val DarkHeroSubtext = Color(0xFFA0A6AB)
val DarkLostQuickCard = Color(0xFF202325)
val DarkLostQuickBorder = Color(0xFF202325)
val DarkLostQuickIconBg = Color(0xFF3A2422)
val DarkOnLostQuickCard = Color(0xFFE8EAEB)
val DarkFoundQuickCard = Color(0xFF202325)
val DarkFoundQuickBorder = Color(0xFF202325)
val DarkFoundQuickIconBg = Color(0xFF1C3226)
val DarkOnFoundQuickCard = Color(0xFFE8EAEB)
