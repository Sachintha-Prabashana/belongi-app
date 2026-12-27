package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

enum class PasswordStrength(@param:StringRes val labelRes: Int, val filledSegments: Int) {
    WEAK(R.string.password_strength_weak, 1),
    FAIR(R.string.password_strength_fair, 2),
    STRONG(R.string.password_strength_strong, 3)
}

data class PasswordRequirement(
    val label: String,
    val isMet: Boolean
)

/**
 * 3-segment password strength meter matching the Reset Password screen in belongi-ui.pen.
 */
@Composable
fun AppPasswordStrength(
    strength: PasswordStrength,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val activeColor = when (strength) {
        PasswordStrength.WEAK -> colorScheme.error
        PasswordStrength.FAIR -> colorScheme.tertiary
        PasswordStrength.STRONG -> colorScheme.secondary
    }
    val labelColor = when (strength) {
        PasswordStrength.WEAK -> colorScheme.error
        PasswordStrength.FAIR -> colorScheme.onTertiaryContainer
        PasswordStrength.STRONG -> colorScheme.onSecondaryContainer
    }
    val trackColor = colorScheme.surfaceContainerHigh

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.password_strength_label),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(strength.labelRes),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = labelColor
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(3) { index ->
                val isFilled = index < strength.filledSegments
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (isFilled) activeColor else trackColor)
                )
            }
        }
    }
}

/**
 * Bordered checklist card showing live password rule completion on Reset Password.
 */
@Composable
fun AppPasswordRequirementsCard(
    requirements: List<PasswordRequirement>,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            requirements.forEach { requirement ->
                val tint = if (requirement.isMet) {
                    colorScheme.onSecondaryContainer
                } else {
                    colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_circle_check),
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = tint
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = requirement.label,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = if (requirement.isMet) colorScheme.onSurface else colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(name = "AppPasswordStrength — Light", showBackground = true)
@Preview(name = "AppPasswordStrength — Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppPasswordStrengthPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AppPasswordStrength(strength = PasswordStrength.STRONG)
                AppPasswordRequirementsCard(
                    requirements = listOf(
                        PasswordRequirement("At least 8 characters", true),
                        PasswordRequirement("One uppercase letter and a number", true),
                        PasswordRequirement("One special character (!@#$)", false)
                    )
                )
            }
        }
    }
}
