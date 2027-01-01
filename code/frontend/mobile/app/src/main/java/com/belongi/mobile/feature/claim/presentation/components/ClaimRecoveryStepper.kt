package com.belongi.mobile.feature.claim.presentation.components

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
import com.belongi.mobile.feature.claim.domain.model.ClaimStatus
import com.belongi.mobile.ui.theme.BelongiTheme

@Composable
fun ClaimRecoveryStepper(
    status: ClaimStatus,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val border = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)

    val activeStep = when (status) {
        ClaimStatus.PENDING -> 2
        ClaimStatus.APPROVED -> 3
        ClaimStatus.COMPLETED -> 5
        ClaimStatus.REJECTED, ClaimStatus.WITHDRAWN -> 1
    }

    val labels = listOf(
        stringResource(R.string.claim_step_submitted),
        stringResource(R.string.claim_step_approved),
        stringResource(R.string.claim_step_handover),
        stringResource(R.string.claim_step_recovered)
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colorScheme.surface,
        border = border
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            labels.forEachIndexed { idx, label ->
                val stepNum = idx + 1
                val isDone = stepNum < activeStep
                val isCurrent = stepNum == activeStep &&
                    status != ClaimStatus.REJECTED &&
                    status != ClaimStatus.WITHDRAWN

                val circleBg = when {
                    isDone -> colorScheme.secondary
                    isCurrent -> colorScheme.primary
                    else -> colorScheme.surfaceVariant
                }
                val circleFg = when {
                    isDone -> colorScheme.onSecondary
                    isCurrent -> colorScheme.onPrimary
                    else -> colorScheme.onSurfaceVariant
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(circleBg),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isDone) {
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                modifier = Modifier.size(13.dp),
                                tint = circleFg
                            )
                        } else {
                            Text(
                                text = stepNum.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = circleFg
                            )
                        }
                    }

                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isDone || isCurrent) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (isDone || isCurrent) {
                            colorScheme.onSurface
                        } else {
                            colorScheme.onSurfaceVariant
                        },
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Preview(name = "ClaimRecoveryStepper — Light", showBackground = true)
@Preview(
    name = "ClaimRecoveryStepper — Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ClaimRecoveryStepperPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            ClaimRecoveryStepper(
                status = ClaimStatus.APPROVED,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
