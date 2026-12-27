package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.belongi.mobile.ui.theme.BelongiTheme

/**
 * Single-field-backed OTP input row matching belongi-ui.pen (6 boxes, 56dp height, 12dp radius).
 * Using one BasicTextField ensures clipboard paste, backspace, autofill, and TalkBack work seamlessly.
 */
@Composable
fun AppOtpInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    otpLength: Int = 6,
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val errorText = errorMessage?.takeIf { it.isNotBlank() }
    val showError = isError || errorText != null

    val caretTransition = rememberInfiniteTransition(label = "otp_caret")
    val caretAlpha by caretTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550),
            repeatMode = RepeatMode.Reverse
        ),
        label = "otp_caret_alpha"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        BasicTextField(
            value = value,
            onValueChange = { incoming ->
                val digitsOnly = incoming.filter { it.isDigit() }.take(otpLength)
                onValueChange(digitsOnly)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true,
            interactionSource = interactionSource,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            decorationBox = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(otpLength) { index ->
                        val char = value.getOrNull(index)
                        val isActiveBox = isFocused &&
                            (index == value.length || (value.length == otpLength && index == otpLength - 1))

                        val boxBackground = if (char != null) {
                            colorScheme.surface
                        } else {
                            colorScheme.surfaceContainerLow
                        }
                        val borderWidth = if (isActiveBox && !showError) 2.dp else 1.dp
                        val borderColor = when {
                            showError -> colorScheme.error
                            isActiveBox -> colorScheme.primary
                            char != null -> colorScheme.outline
                            else -> colorScheme.outlineVariant
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(boxBackground, MaterialTheme.shapes.small)
                                .border(borderWidth, borderColor, MaterialTheme.shapes.small),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                char != null -> {
                                    Text(
                                        text = char.toString(),
                                        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp),
                                        color = colorScheme.onSurface
                                    )
                                }

                                isActiveBox -> {
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(22.dp)
                                            .alpha(caretAlpha)
                                            .background(colorScheme.primary)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        )

        if (errorText != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = colorScheme.error
            )
        }
    }
}

@Preview(name = "AppOtpInput — Light", showBackground = true)
@Preview(name = "AppOtpInput — Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppOtpInputPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                AppOtpInput(value = "4826", onValueChange = {})
                AppOtpInput(
                    value = "482619",
                    onValueChange = {},
                    isError = true,
                    errorMessage = "That code is incorrect. 2 attempts remaining."
                )
            }
        }
    }
}
