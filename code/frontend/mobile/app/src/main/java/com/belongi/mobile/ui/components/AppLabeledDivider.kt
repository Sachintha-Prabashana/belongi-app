package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.ui.theme.BelongiTheme

/**
 * Horizontal divider with centered muted label (e.g. "or continue with" on Login).
 */
@Composable
fun AppLabeledDivider(
    label: String,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = colorScheme.outline
        )
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp),
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = colorScheme.outline
        )
    }
}

@Preview(name = "AppLabeledDivider — Light", showBackground = true)
@Preview(name = "AppLabeledDivider — Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppLabeledDividerPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            AppLabeledDivider(
                label = "or continue with",
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
