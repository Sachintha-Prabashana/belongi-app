package com.belongi.mobile.feature.admin.item.presentation

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemSummary
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.presentation.rememberRelativeTimeLabel
import com.belongi.mobile.feature.item.presentation.toPillStyle
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
import com.belongi.mobile.ui.components.AppRemoteImage
import com.belongi.mobile.ui.components.AppStatusPill
import com.belongi.mobile.ui.theme.BelongiTheme

@Composable
fun AdminItemModerationCard(
    item: ItemSummary,
    isMutating: Boolean,
    onCardClick: () -> Unit,
    onCloseClick: () -> Unit,
    onReopenOrRestoreClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val border = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)
    val typePill = item.itemType.toPillStyle()
    val statusPill = item.status.toPillStyle()
    val relTime = rememberRelativeTimeLabel(
        createdAtIso = item.createdAt,
        fallbackEventDate = item.eventDate
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colorScheme.surface,
        border = border
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClick = onCardClick)
                    .padding(start = 14.dp, end = 14.dp, top = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppRemoteImage(
                    model = item.thumbnailUrl,
                    contentDescription = item.title,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(MaterialTheme.shapes.small),
                    fallbackIconSize = 24.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.categoryName} · ${item.city} · $relTime",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppStatusPill(
                            text = typePill.label,
                            containerColor = typePill.containerColor,
                            contentColor = typePill.contentColor
                        )
                        AppStatusPill(
                            text = statusPill.label,
                            containerColor = statusPill.containerColor,
                            contentColor = statusPill.contentColor
                        )
                    }
                }
            }

            // Context-aware Moderation Action Row
            when (item.status) {
                ItemStatus.OPEN -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppButton(
                            text = stringResource(R.string.admin_items_action_close),
                            onClick = onCloseClick,
                            variant = AppButtonVariant.SECONDARY,
                            enabled = !isMutating,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        )
                        AppButton(
                            text = stringResource(R.string.admin_items_action_remove),
                            onClick = onRemoveClick,
                            variant = AppButtonVariant.DESTRUCTIVE,
                            leadingIcon = painterResource(R.drawable.ic_trash_2),
                            isLoading = isMutating,
                            modifier = Modifier
                                .weight(1.25f)
                                .height(42.dp)
                        )
                    }
                }

                ItemStatus.CLOSED -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppButton(
                            text = stringResource(R.string.admin_items_action_reopen),
                            onClick = onReopenOrRestoreClick,
                            variant = AppButtonVariant.SECONDARY,
                            isLoading = isMutating,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        )
                        AppButton(
                            text = stringResource(R.string.admin_items_action_remove),
                            onClick = onRemoveClick,
                            variant = AppButtonVariant.DESTRUCTIVE,
                            leadingIcon = painterResource(R.drawable.ic_trash_2),
                            enabled = !isMutating,
                            modifier = Modifier
                                .weight(1.25f)
                                .height(42.dp)
                        )
                    }
                }

                ItemStatus.REMOVED -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
                    ) {
                        AppButton(
                            text = stringResource(R.string.admin_items_action_restore),
                            onClick = onReopenOrRestoreClick,
                            variant = AppButtonVariant.ACCENT,
                            leadingIcon = painterResource(R.drawable.ic_refresh_cw),
                            isLoading = isMutating,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                        )
                    }
                }

                ItemStatus.RESOLVED -> {
                    Text(
                        text = stringResource(R.string.admin_items_resolved_note),
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
                    )
                }
            }
        }
    }
}

@Preview(name = "AdminModCard OPEN — Light", showBackground = true, widthDp = 390)
@Preview(
    name = "AdminModCard REMOVED — Dark",
    showBackground = true,
    widthDp = 390,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AdminItemModerationCardPreview() {
    BelongiTheme {
        val isDark = isSystemInDarkTheme()
        Surface(color = MaterialTheme.colorScheme.background) {
            AdminItemModerationCard(
                item = ItemSummary(
                    id = 1L,
                    title = if (isDark) "Crypto Giveaway Flyer" else "iPhone 15 Pro Max",
                    itemType = ItemType.FOUND,
                    status = if (isDark) ItemStatus.REMOVED else ItemStatus.OPEN,
                    categoryId = 2L,
                    categoryName = "Electronics",
                    locationName = "Colombo 03",
                    city = "Colombo 03",
                    eventDate = "2026-12-30"
                ),
                isMutating = false,
                onCardClick = {},
                onCloseClick = {},
                onReopenOrRestoreClick = {},
                onRemoveClick = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
