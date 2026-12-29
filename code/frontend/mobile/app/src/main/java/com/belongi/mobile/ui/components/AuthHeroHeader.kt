package com.belongi.mobile.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.belongi.mobile.R

/**
 * Subtle decorative curved accents pinned to the top-right corner of auth screens.
 * Uses theme container tokens so Light and Dark modes harmonize automatically.
 */
@Composable
fun AuthCornerDecor(modifier: Modifier = Modifier) {
    val outerColor = MaterialTheme.colorScheme.primaryContainer
    val innerColor = MaterialTheme.colorScheme.secondaryContainer

    Canvas(modifier = modifier) {
        drawCircle(
            color = outerColor,
            radius = 118.dp.toPx(),
            center = Offset(x = size.width - 34.dp.toPx(), y = 26.dp.toPx())
        )
        drawCircle(
            color = innerColor,
            radius = 88.dp.toPx(),
            center = Offset(x = size.width - 16.dp.toPx(), y = 24.dp.toPx())
        )
    }
}

/**
 * Centered hero brand header shared by Login and Register (matches belongi-ui.pen).
 */
@Composable
fun AuthHeroHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    logoSize: Dp = 64.dp
) {
    val colorScheme = MaterialTheme.colorScheme
    val wordmark = buildAnnotatedString {
        withStyle(SpanStyle(color = colorScheme.onBackground)) {
            append(stringResource(R.string.app_name_prefix))
        }
        withStyle(SpanStyle(color = colorScheme.primary)) {
            append(stringResource(R.string.app_name_accent))
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AppBrandMark(
                size = logoSize,
                contentDescription = stringResource(R.string.cd_belongi_logo)
            )
            Text(
                text = wordmark,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.8).sp
                )
            )
        }

        Column(
            modifier = Modifier.padding(top = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp
                ),
                color = colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
