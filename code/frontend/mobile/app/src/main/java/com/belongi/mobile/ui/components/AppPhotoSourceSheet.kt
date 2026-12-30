package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

/**
 * Compact borderless WhatsApp / Material Design 3 icon-pair bottom sheet (~188dp tall)
 * for picking between Camera capture and Gallery selection. Dismisses via drag handle,
 * swipe down, or tapping outside the sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppPhotoSourceSheet(
    remainingSlots: Int,
    onTakePhotoClick: () -> Unit,
    onChooseGalleryClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = isSystemInDarkTheme()
    val colorScheme = MaterialTheme.colorScheme

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surface,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        AppPhotoSourceSheetContent(
            onTakePhotoClick = onTakePhotoClick,
            onChooseGalleryClick = onChooseGalleryClick
        )
    }
}

@Composable
internal fun AppPhotoSourceSheetContent(
    onTakePhotoClick: () -> Unit,
    onChooseGalleryClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = stringResource(R.string.photo_source_sheet_title),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompactPhotoSourceAction(
                label = stringResource(R.string.photo_source_camera_label),
                icon = painterResource(R.drawable.ic_camera),
                onClick = onTakePhotoClick
            )

            CompactPhotoSourceAction(
                label = stringResource(R.string.photo_source_gallery_title_short),
                icon = painterResource(R.drawable.ic_image),
                onClick = onChooseGalleryClick
            )
        }
    }
}

@Composable
private fun CompactPhotoSourceAction(
    label: String,
    icon: Painter,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .widthIn(min = 84.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = icon,
                contentDescription = label,
                modifier = Modifier.size(24.dp),
                tint = colorScheme.onPrimaryContainer
            )
        }

        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(name = "AppPhotoSourceSheet — Light", showBackground = true, widthDp = 390)
@Preview(
    name = "AppPhotoSourceSheet — Dark",
    showBackground = true,
    widthDp = 390,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AppPhotoSourceSheetPreview() {
    BelongiTheme {
        val isDark = isSystemInDarkTheme()
        Surface(
            color = if (isDark) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.extraLarge
        ) {
            AppPhotoSourceSheetContent(
                onTakePhotoClick = {},
                onChooseGalleryClick = {}
            )
        }
    }
}
