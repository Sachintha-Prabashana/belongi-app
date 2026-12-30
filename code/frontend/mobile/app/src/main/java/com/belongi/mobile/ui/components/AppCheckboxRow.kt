package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

/**
 * Rounded checkbox with label matching belongi-ui.pen (20dp box, 8dp extraSmall shape,
 * 48dp minimum touch target height). Used for "Remember me" and Terms acceptance.
 */
@Composable
fun AppCheckboxRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    AppCheckboxRow(
        checked = checked,
        onCheckedChange = onCheckedChange,
        label = AnnotatedString(label),
        modifier = modifier,
        enabled = enabled
    )
}

@Composable
fun AppCheckboxRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: AnnotatedString,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = BelongiTheme.colors
    val boxShape = MaterialTheme.shapes.extraSmall
    val boxColor = if (checked) extendedColors.brandSolidFill else colorScheme.surface
    val borderColor = if (checked) extendedColors.brandSolidFill else colorScheme.outline

    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(boxShape)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = onCheckedChange
            )
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(boxShape)
                .background(boxColor, boxShape)
                .border(
                    width = if (checked) 0.dp else 1.5.dp,
                    color = borderColor,
                    shape = boxShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = extendedColors.onBrandSolidFill
                )
            }
        }
        Spacer(modifier = Modifier.width(9.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = if (enabled) colorScheme.onSurface else colorScheme.onSurfaceVariant
        )
    }
}

@Preview(name = "AppCheckboxRow — Light", showBackground = true)
@Preview(name = "AppCheckboxRow — Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppCheckboxRowPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AppCheckboxRow(checked = true, onCheckedChange = {}, label = "Remember me")
                AppCheckboxRow(
                    checked = false,
                    onCheckedChange = {},
                    label = "I agree to the Terms & Privacy Policy"
                )
            }
        }
    }
}
