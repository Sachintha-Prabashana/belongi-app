package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.ui.theme.BelongiTheme

/**
 * Centered footer prompt with bold primary action link
 * (e.g. "New to Belongi? Create account", "Already have an account? Sign in").
 */
@Composable
fun AppAuthFooterLink(
    promptText: String,
    actionText: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = promptText,
            style = MaterialTheme.typography.bodySmall,
            color = colorScheme.onSurfaceVariant
        )
        Text(
            text = actionText,
            modifier = Modifier
                .clip(MaterialTheme.shapes.extraSmall)
                .clickable(role = Role.Button, onClick = onActionClick)
                .padding(horizontal = 6.dp, vertical = 8.dp),
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = colorScheme.primary
        )
    }
}

@Preview(name = "AppAuthFooterLink — Light", showBackground = true)
@Preview(name = "AppAuthFooterLink — Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppAuthFooterLinkPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            AppAuthFooterLink(
                promptText = "New to Belongi?",
                actionText = "Create account",
                onActionClick = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
