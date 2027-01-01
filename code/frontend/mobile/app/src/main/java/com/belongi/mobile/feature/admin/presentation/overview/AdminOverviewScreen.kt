package com.belongi.mobile.feature.admin.presentation.overview

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.feature.admin.domain.usecase.GetAdminOverviewUseCase
import com.belongi.mobile.ui.components.AppStatusPill
import com.belongi.mobile.ui.layout.LocalAppWindowSize
import com.belongi.mobile.ui.layout.ProvideAppWindowSize
import com.belongi.mobile.ui.theme.BelongiTheme

@Composable
fun AdminOverviewScreen(
    overview: AdminOverviewUiModel,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val cardBorder = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)
    val windowSize = LocalAppWindowSize.current
    val kpiColumns = if (windowSize.isExpanded) 4 else 2

    val chartCard: @Composable (Modifier) -> Unit = { cardModifier ->
        Surface(
            modifier = cardModifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = colorScheme.surface,
            border = cardBorder
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.admin_chart_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.admin_chart_period),
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.primary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    overview.weeklyBars.forEach { bar ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .width(26.dp)
                                    .height(74.dp)
                                    .clip(MaterialTheme.shapes.extraSmall)
                                    .background(colorScheme.surfaceVariant)
                                    .padding(3.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.Bottom),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp * bar.reportedFraction)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(colorScheme.primary)
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp * bar.recoveredFraction)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(colorScheme.secondary)
                                )
                            }
                            Text(
                                text = stringResource(bar.dayLabelRes),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    val queueSection: @Composable (Modifier) -> Unit = { sectionModifier ->
        Column(
            modifier = sectionModifier,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.admin_queue_section_title),
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.onBackground
            )

            overview.attentionItems.forEach { queueItem ->
                val (badgeBg, badgeFg) = resolveToneColors(queueItem.tone)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = colorScheme.surface,
                    border = cardBorder
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = stringResource(queueItem.titleRes),
                                style = MaterialTheme.typography.titleSmall,
                                color = colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(queueItem.metaRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                        AppStatusPill(
                            text = stringResource(queueItem.badgeRes),
                            containerColor = badgeBg,
                            contentColor = badgeFg
                        )
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = if (windowSize.isTabletOrLarger) Alignment.TopCenter else Alignment.TopStart
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (windowSize.isExpanded) {
                        Modifier.widthIn(max = 1080.dp)
                    } else if (windowSize.isMedium) {
                        Modifier.widthIn(max = 760.dp)
                    } else {
                        Modifier
                    }
                )
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                overview.kpis.chunked(kpiColumns).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            AdminKpiCard(
                                item = item,
                                border = cardBorder,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(kpiColumns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            if (windowSize.isExpanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    chartCard(Modifier.weight(1.1f))
                    queueSection(Modifier.weight(1f))
                }
            } else {
                chartCard(Modifier)
                queueSection(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    item: AdminKpiUiModel,
    border: BorderStroke?,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val (discBg, discFg) = resolveToneColors(item.tone)

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = colorScheme.surface,
        border = border
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(item.labelRes),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(MaterialTheme.shapes.extraSmall)
                        .background(discBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(item.iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = discFg
                    )
                }
            }
            Text(
                text = item.value,
                style = MaterialTheme.typography.headlineMedium,
                color = colorScheme.onSurface
            )
            Text(
                text = stringResource(item.deltaRes),
                style = MaterialTheme.typography.labelMedium,
                color = discFg
            )
        }
    }
}

@Composable
private fun resolveToneColors(tone: AdminAccentTone): Pair<Color, Color> {
    val cs = MaterialTheme.colorScheme
    return when (tone) {
        AdminAccentTone.PRIMARY -> cs.primaryContainer to cs.onPrimaryContainer
        AdminAccentTone.SUCCESS -> cs.secondaryContainer to cs.onSecondaryContainer
        AdminAccentTone.WARNING -> cs.tertiaryContainer to cs.onTertiaryContainer
        AdminAccentTone.ERROR -> cs.errorContainer to cs.onErrorContainer
    }
}

@Preview(name = "AdminOverview — Light", showBackground = true, widthDp = 390, heightDp = 720)
@Preview(
    name = "AdminOverview — Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 720,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AdminOverviewScreenPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            AdminOverviewScreen(overview = GetAdminOverviewUseCase()().toUiModel())
        }
    }
}
