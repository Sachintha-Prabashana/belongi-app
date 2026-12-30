package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

/**
 * Standard labeled input field matching belongi-ui.pen (52dp height, 12dp radius).
 * Supports optional leading icon, password visibility toggle, helper text, and
 * an inline red error label rendered directly below the field.
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: Painter? = null,
    isPassword: Boolean = false,
    trailingContent: (@Composable () -> Unit)? = null,
    supportingText: String? = null,
    errorMessage: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    val errorText = errorMessage?.takeIf { it.isNotBlank() }
    val hasError = errorText != null
    val borderWidth = if (isFocused && !hasError) 2.dp else 1.dp
    val borderColor = when {
        hasError -> colorScheme.error
        isFocused -> colorScheme.primary
        else -> colorScheme.outline
    }
    val leadingIconTint = when {
        !enabled -> colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
        hasError -> colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        isFocused -> colorScheme.primary
        else -> colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    }
    val containerColor = if (enabled) colorScheme.surface else colorScheme.surfaceContainerHigh
    val visualTransformation = if (isPassword && !passwordVisible) {
        PasswordVisualTransformation()
    } else {
        VisualTransformation.None
    }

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
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(7.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(containerColor, MaterialTheme.shapes.small)
                    .border(borderWidth, borderColor, MaterialTheme.shapes.small),
                enabled = enabled && onClick == null,
                readOnly = readOnly || onClick != null,
                singleLine = singleLine,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = if (enabled) colorScheme.onSurface else colorScheme.onSurfaceVariant
                ),
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                interactionSource = interactionSource,
                visualTransformation = visualTransformation,
                cursorBrush = SolidColor(if (hasError) colorScheme.error else colorScheme.primary),
                decorationBox = { innerTextField ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (leadingIcon != null) {
                            Icon(
                                painter = leadingIcon,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = leadingIconTint
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }

                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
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

                        when {
                            isPassword -> {
                                val toggleLabel = stringResource(
                                    if (passwordVisible) R.string.cd_hide_password else R.string.cd_show_password
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .clickable(
                                            enabled = enabled,
                                            role = Role.Button,
                                            onClickLabel = toggleLabel
                                        ) { passwordVisible = !passwordVisible },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(
                                            if (passwordVisible) R.drawable.ic_eye_off else R.drawable.ic_eye
                                        ),
                                        contentDescription = toggleLabel,
                                        modifier = Modifier.size(18.dp),
                                        tint = colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            trailingContent != null -> {
                                Spacer(modifier = Modifier.width(8.dp))
                                trailingContent()
                            }
                        }
                    }
                }
            )

            if (onClick != null) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(MaterialTheme.shapes.small)
                        .clickable(
                            enabled = enabled,
                            role = Role.Button,
                            onClick = onClick
                        )
                )
            }
        }

        // Inline error label directly below input field (replaces supportingText when present)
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

@Preview(name = "AppTextField — Light", showBackground = true)
@Preview(name = "AppTextField — Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppTextFieldPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AppTextField(
                    value = "",
                    onValueChange = {},
                    label = "Email address",
                    placeholder = "you@example.com",
                    leadingIcon = painterResource(R.drawable.ic_mail)
                )
                AppTextField(
                    value = "Passw0rd!23",
                    onValueChange = {},
                    label = "Password",
                    leadingIcon = painterResource(R.drawable.ic_lock),
                    isPassword = true,
                    supportingText = "At least 8 characters with a number"
                )
                AppTextField(
                    value = "wrong@",
                    onValueChange = {},
                    label = "Email address",
                    leadingIcon = painterResource(R.drawable.ic_mail),
                    errorMessage = "No account found with this email"
                )
                AppTextField(
                    value = "123",
                    onValueChange = {},
                    label = "Password",
                    leadingIcon = painterResource(R.drawable.ic_lock),
                    isPassword = true,
                    errorMessage = "Password must be at least 8 characters"
                )
            }
        }
    }
}
