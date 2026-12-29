package com.belongi.mobile.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Feature-agnostic horizontal swipe container that slides the foreground card
 * right-to-left to reveal Edit and Delete action tiles underneath on the right.
 * Includes TalkBack customActions so actions stay accessible without gestures.
 */
@Composable
fun AppSwipeRevealCard(
    isRevealed: Boolean,
    onRevealChange: (Boolean) -> Unit,
    editLabel: String,
    editIcon: Painter,
    onEditClick: () -> Unit,
    deleteLabel: String,
    deleteIcon: Painter,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val trayWidthPx = with(density) { 128.dp.toPx() }
    val snapThresholdPx = trayWidthPx * 0.4f
    val offsetX = remember(trayWidthPx) {
        Animatable(if (isRevealed) -trayWidthPx else 0f)
    }
    val scope = rememberCoroutineScope()

    LaunchedEffect(isRevealed) {
        val target = if (isRevealed) -trayWidthPx else 0f
        if (offsetX.value != target) {
            offsetX.animateTo(
                targetValue = target,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    val dragState = rememberDraggableState { delta ->
        scope.launch {
            val next = (offsetX.value + delta).coerceIn(-trayWidthPx, 0f)
            offsetX.snapTo(next)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(label = editLabel) {
                        onEditClick()
                        true
                    },
                    CustomAccessibilityAction(label = deleteLabel) {
                        onDeleteClick()
                        true
                    }
                )
            }
    ) {
        // Right-aligned revealed action tray (Edit + Delete)
        // Only composed while sliding/open so it never peeks behind closed cards.
        if (offsetX.value < -1f) {
            Row(
                modifier = Modifier
                    .matchParentSize()
                    .padding(start = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SwipeActionTile(
                    label = editLabel,
                    icon = editIcon,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = {
                        onRevealChange(false)
                        onEditClick()
                    },
                    modifier = Modifier.width(58.dp)
                )
                SwipeActionTile(
                    label = deleteLabel,
                    icon = deleteIcon,
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    onClick = {
                        onRevealChange(false)
                        onDeleteClick()
                    },
                    modifier = Modifier.width(58.dp)
                )
            }
        }

        // Foreground draggable card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .draggable(
                    state = dragState,
                    orientation = Orientation.Horizontal,
                    onDragStopped = {
                        val shouldReveal = offsetX.value <= -snapThresholdPx
                        onRevealChange(shouldReveal)
                        val target = if (shouldReveal) -trayWidthPx else 0f
                        scope.launch {
                            offsetX.animateTo(
                                targetValue = target,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        }
                    }
                )
        ) {
            content()
        }
    }
}

@Composable
private fun SwipeActionTile(
    label: String,
    icon: Painter,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxHeight()
            .clip(MaterialTheme.shapes.small)
            .clickable(role = Role.Button, onClick = onClick),
        shape = MaterialTheme.shapes.small,
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
        ) {
            Icon(
                painter = icon,
                contentDescription = label,
                modifier = Modifier.size(16.dp),
                tint = contentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor,
                maxLines = 1
            )
        }
    }
}
