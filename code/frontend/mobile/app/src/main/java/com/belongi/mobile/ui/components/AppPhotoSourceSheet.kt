package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

/**
 * Reusable bottom sheet letting the user choose between capturing a photo with the camera
 * or selecting existing images from the device gallery.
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
            remainingSlots = remainingSlots,
            onTakePhotoClick = onTakePhotoClick,
            onChooseGalleryClick = onChooseGalleryClick,
            onDismiss = onDismiss
        )
    }
}

@Composable
internal fun AppPhotoSourceSheetContent(
    remainingSlots: Int,
    onTakePhotoClick: () -> Unit,
    onChooseGalleryClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val cardBorder = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)
    val gallerySub = if (remainingSlots <= 1) {
        stringResource(R.string.photo_source_gallery_subtitle_single)
    } else {
        stringResource(R.string.photo_source_gallery_subtitle, remainingSlots)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = stringResource(R.string.photo_source_sheet_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.photo_source_sheet_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        PhotoSourceOptionCard(
            title = stringResource(R.string.photo_source_camera_title),
            subtitle = stringResource(R.string.photo_source_camera_subtitle),
            icon = painterResource(R.drawable.ic_camera),
            border = cardBorder,
            onClick = onTakePhotoClick
        )

        PhotoSourceOptionCard(
            title = stringResource(R.string.photo_source_gallery_title),
            subtitle = gallerySub,
            icon = painterResource(R.drawable.ic_image),
            border = cardBorder,
            onClick = onChooseGalleryClick
        )

        AppButton(
            text = stringResource(R.string.photo_source_cancel),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
            variant = AppButtonVariant.GHOST
        )
    }
}

@Composable
private fun PhotoSourceOptionCard(
    title: String,
    subtitle: String,
    icon: Painter,
    border: BorderStroke?,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colorScheme.surface,
        border = border
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = colorScheme.onPrimaryContainer
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )
            }

            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = BelongiTheme.colors.textMuted
            )
        }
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
                remainingSlots = 4,
                onTakePhotoClick = {},
                onChooseGalleryClick = {},
                onDismiss = {}
            )
        }
    }
}
