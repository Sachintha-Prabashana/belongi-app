package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

/**
 * Multi-line labeled text area matching AppTextField design tokens (12dp radius, themed border,
 * optional live character counter, and inline error label).
 */
@Composable
fun AppTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    minHeight: Dp = 116.dp,
    maxLength: Int? = null,
    supportingText: String? = null,
    errorMessage: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    enabled: Boolean = true
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val errorText = errorMessage?.takeIf { it.isNotBlank() }
    val hasError = errorText != null
    val borderWidth = if (isFocused && !hasError) 2.dp else 1.dp
    val borderColor = when {
        hasError -> colorScheme.error
        isFocused -> colorScheme.primary
        else -> colorScheme.outline
    }
    val containerColor = if (enabled) colorScheme.surface else colorScheme.surfaceContainerHigh

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (errorText != null) {
                    Modifier.semantics { error(errorText) }
                } else {
                    Modifier
                }
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurface
            )
            if (maxLength != null) {
                Text(
                    text = stringResource(R.string.text_area_char_counter, value.length, maxLength),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (value.length > maxLength) colorScheme.error else BelongiTheme.colors.textMuted
                )
            }
        }
        Spacer(modifier = Modifier.height(7.dp))

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .clip(MaterialTheme.shapes.small)
                .background(containerColor, MaterialTheme.shapes.small)
                .border(borderWidth, borderColor, MaterialTheme.shapes.small),
            enabled = enabled,
            singleLine = false,
            maxLines = 8,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = if (enabled) colorScheme.onSurface else colorScheme.onSurfaceVariant
            ),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            cursorBrush = SolidColor(if (hasError) colorScheme.error else colorScheme.primary),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = Alignment.TopStart
                ) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        )
                    }
                    innerTextField()
                }
            }
        )

        val message = if (hasError) errorMessage else supportingText
        if (!message.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = if (hasError) colorScheme.error else colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(name = "AppTextArea — Light", showBackground = true)
@Preview(name = "AppTextArea — Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppTextAreaPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AppTextArea(
                    value = "Black leather bifold wallet with a small scratch on the front corner.",
                    onValueChange = {},
                    label = "Description",
                    maxLength = 2000
                )
                AppTextArea(
                    value = "",
                    onValueChange = {},
                    label = "Description",
                    placeholder = "Describe brand, color, and distinguishing marks…",
                    maxLength = 2000,
                    errorMessage = "Description is required"
                )
            }
        }
    }
}
