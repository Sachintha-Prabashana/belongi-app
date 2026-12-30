package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

/**
 * Feature-agnostic remote/local image surface backed by Coil AsyncImage with a themed vector
 * icon fallback when [model] is null, blank, in Compose Preview, or fails to load.
 */
@Composable
fun AppRemoteImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    fallbackIcon: Painter = painterResource(R.drawable.ic_package_search),
    fallbackIconSize: Dp = 32.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    fallbackIconTint: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
    contentScale: ContentScale = ContentScale.Crop
) {
    val isInPreview = LocalInspectionMode.current
    val hasValidModel = when (model) {
        null -> false
        is String -> model.isNotBlank()
        else -> true
    }
    var loadFailed by remember(model) { mutableStateOf(false) }

    Box(
        modifier = modifier.background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        if (!hasValidModel || isInPreview || loadFailed) {
            Icon(
                painter = fallbackIcon,
                contentDescription = contentDescription,
                modifier = Modifier.size(fallbackIconSize),
                tint = fallbackIconTint
            )
        } else {
            AsyncImage(
                model = model,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale,
                onError = { loadFailed = true }
            )
        }
    }
}

@Preview(name = "AppRemoteImage — Light", showBackground = true)
@Preview(name = "AppRemoteImage — Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppRemoteImagePreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            AppRemoteImage(
                model = null,
                contentDescription = null,
                modifier = Modifier
                    .padding(16.dp)
                    .size(120.dp)
            )
        }
    }
}
