package com.belongi.mobile.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// The shape scale from belongi-ui.pen (01 Brand & Design System -> Radii: 8, 12, 16, 20, 28dp).
// Screens use MaterialTheme.shapes; full pills (search bar, chips, FAB) use CircleShape.
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),   // Badges, tags, checkboxes, small icon boxes
    small = RoundedCornerShape(12.dp),       // radius-sm: text inputs, OTP boxes, thumbnails
    medium = RoundedCornerShape(16.dp),      // radius-md: item cards, primary/secondary buttons
    large = RoundedCornerShape(20.dp),       // Feature cards, section containers, dialogs
    extraLarge = RoundedCornerShape(28.dp)   // Bottom sheets and large modal containers
)
