package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

@Immutable
data class AppPhotoSlot(
    val id: String,
    val model: Any?,
    val contentDescription: String? = null
)

/**
 * Horizontal 0..maxPhotos photo picker strip matching belongi-ui.pen (Report Lost/Found Photo Row).
 * Renders both local gallery URIs and remote Cloudflare R2 URLs via [AppRemoteImage].
 */
@Composable
fun AppPhotoPickerRow(
    photos: List<AppPhotoSlot>,
    onAddClick: () -> Unit,
    onRemoveClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    maxPhotos: Int = 4,
    enabled: Boolean = true,
    errorMessage: String? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val canAddMore = photos.size < maxPhotos

    Column(modifier = modifier.fillMaxWidth()) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(photos, key = { it.id }) { slot ->
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(MaterialTheme.shapes.medium)
                ) {
                    AppRemoteImage(
                        model = slot.model,
                        contentDescription = slot.contentDescription
                            ?: stringResource(R.string.cd_item_photo),
                        modifier = Modifier.fillMaxSize(),
                        fallbackIcon = painterResource(R.drawable.ic_camera),
                        fallbackIconSize = 28.dp
                    )

                    if (enabled) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(colorScheme.scrim.copy(alpha = 0.72f))
                                .clickable(
                                    role = Role.Button,
                                    onClick = { onRemoveClick(slot.id) }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_x),
                                contentDescription = stringResource(R.string.cd_remove_photo),
                                modifier = Modifier.size(13.dp),
                                tint = colorScheme.onPrimary
                            )
                        }
                    }
                }
            }

            if (canAddMore) {
                item(key = "add_photo_tile") {
                    Surface(
                        onClick = onAddClick,
                        enabled = enabled,
                        modifier = Modifier.size(92.dp),
                        shape = MaterialTheme.shapes.medium,
                        color = colorScheme.surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (!errorMessage.isNullOrBlank()) {
                                colorScheme.error
                            } else {
                                colorScheme.outline
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_camera),
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                                tint = colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = stringResource(R.string.photo_picker_add_label),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = colorScheme.primary
                            )
                        }
                    }
                }
            }

            if (photos.isEmpty()) {
                item(key = "photo_hint_copy") {
                    Column(
                        modifier = Modifier.padding(start = 4.dp, end = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.photo_picker_hint_title, maxPhotos),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.photo_picker_hint_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (photos.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.photo_picker_hint_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )
        }

        if (!errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = colorScheme.error
            )
        }
    }
}

@Preview(name = "AppPhotoPickerRow — Light", showBackground = true, widthDp = 390)
@Preview(
    name = "AppPhotoPickerRow — Dark",
    showBackground = true,
    widthDp = 390,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AppPhotoPickerRowPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AppPhotoPickerRow(
                    photos = emptyList(),
                    onAddClick = {},
                    onRemoveClick = {}
                )
                AppPhotoPickerRow(
                    photos = listOf(
                        AppPhotoSlot(id = "1", model = null),
                        AppPhotoSlot(id = "2", model = null)
                    ),
                    onAddClick = {},
                    onRemoveClick = {}
                )
            }
        }
    }
}
