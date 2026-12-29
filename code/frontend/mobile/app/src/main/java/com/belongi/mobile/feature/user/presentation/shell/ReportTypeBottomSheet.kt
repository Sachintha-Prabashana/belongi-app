package com.belongi.mobile.feature.user.presentation.shell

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
import com.belongi.mobile.ui.theme.BelongiTheme

enum class ReportIntentType {
    LOST,
    FOUND
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportTypeBottomSheet(
    onSelectType: (ReportIntentType) -> Unit,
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
        ReportTypeSheetContent(
            onSelectType = onSelectType,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun ReportTypeSheetContent(
    onSelectType: (ReportIntentType) -> Unit,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val extended = BelongiTheme.colors
    val isDark = isSystemInDarkTheme()
    val cardColor = colorScheme.surface
    val cardBorder = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)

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
                text = stringResource(R.string.user_report_sheet_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.user_report_sheet_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        ReportOptionCard(
            title = stringResource(R.string.user_quick_lost_title),
            subtitle = stringResource(R.string.user_report_lost_option_sub),
            icon = painterResource(R.drawable.ic_search_x),
            iconContainerColor = extended.lostQuickIconBg,
            iconTint = colorScheme.error,
            cardColor = cardColor,
            border = cardBorder,
            onClick = { onSelectType(ReportIntentType.LOST) }
        )

        ReportOptionCard(
            title = stringResource(R.string.user_quick_found_title),
            subtitle = stringResource(R.string.user_report_found_option_sub),
            icon = painterResource(R.drawable.ic_package_check),
            iconContainerColor = extended.foundQuickIconBg,
            iconTint = if (isDark) colorScheme.secondary else colorScheme.onSecondaryContainer,
            cardColor = cardColor,
            border = cardBorder,
            onClick = { onSelectType(ReportIntentType.FOUND) }
        )

        AppButton(
            text = stringResource(R.string.user_report_sheet_cancel),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
            variant = AppButtonVariant.GHOST
        )
    }
}

@Composable
private fun ReportOptionCard(
    title: String,
    subtitle: String,
    icon: Painter,
    iconContainerColor: Color,
    iconTint: Color,
    cardColor: Color,
    border: BorderStroke?,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = cardColor,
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
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    modifier = Modifier.size(21.dp),
                    tint = iconTint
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

@Preview(name = "ReportTypeSheet — Light", showBackground = true, widthDp = 390)
@Preview(
    name = "ReportTypeSheet — Dark",
    showBackground = true,
    widthDp = 390,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ReportTypeBottomSheetPreview() {
    BelongiTheme {
        val isDark = isSystemInDarkTheme()
        Surface(
            color = if (isDark) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.extraLarge
        ) {
            ReportTypeSheetContent(onSelectType = {}, onDismiss = {})
        }
    }
}
