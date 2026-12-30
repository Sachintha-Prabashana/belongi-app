package com.belongi.mobile.feature.admin.category.presentation

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.belongi.mobile.R
import com.belongi.mobile.feature.admin.category.domain.model.AdminCategory
import com.belongi.mobile.ui.components.AppAlertBanner
import com.belongi.mobile.ui.components.AppBannerVariant
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
import com.belongi.mobile.ui.theme.BelongiTheme

@Composable
fun AdminCategoryDeleteDialog(
    state: CategoryDeleteDialogState,
    onConfirmDelete: () -> Unit,
    onDeactivateInstead: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = { if (!state.isSubmitting) onDismiss() }) {
        AdminCategoryDeleteContent(
            state = state,
            onConfirmDelete = onConfirmDelete,
            onDeactivateInstead = onDeactivateInstead,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun AdminCategoryDeleteContent(
    state: CategoryDeleteDialogState,
    onConfirmDelete: () -> Unit,
    onDeactivateInstead: () -> Unit,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val iconContainer = if (state.isBlocked) colorScheme.tertiaryContainer else colorScheme.errorContainer
    val iconTint = if (state.isBlocked) colorScheme.onTertiaryContainer else colorScheme.onErrorContainer
    val iconRes = if (state.isBlocked) R.drawable.ic_circle_alert else R.drawable.ic_trash_2

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = colorScheme.surfaceContainerHighest
    ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(iconContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = iconTint
                    )
                }

                Text(
                    text = stringResource(
                        if (state.isBlocked) {
                            R.string.admin_category_delete_blocked_title
                        } else {
                            R.string.admin_category_delete_title
                        },
                        state.category.name
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    color = colorScheme.onSurface
                )

                Text(
                    text = stringResource(
                        if (state.isBlocked) {
                            R.string.admin_category_delete_blocked_body
                        } else {
                            R.string.admin_category_delete_body
                        }
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )

                if (state.isBlocked) {
                    AppAlertBanner(
                        message = stringResource(R.string.admin_category_delete_blocked_tip),
                        variant = AppBannerVariant.WARNING
                    )
                }

                if (state.errorRes != null) {
                    AppAlertBanner(
                        message = stringResource(state.errorRes),
                        variant = AppBannerVariant.ERROR
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppButton(
                        text = stringResource(R.string.admin_category_delete_close),
                        onClick = onDismiss,
                        modifier = Modifier.weight(0.38f),
                        variant = AppButtonVariant.SECONDARY,
                        enabled = !state.isSubmitting
                    )
                    if (state.isBlocked) {
                        AppButton(
                            text = stringResource(R.string.admin_category_deactivate_instead),
                            onClick = onDeactivateInstead,
                            modifier = Modifier.weight(0.62f),
                            variant = AppButtonVariant.PRIMARY,
                            isLoading = state.isSubmitting
                        )
                    } else {
                        AppButton(
                            text = stringResource(R.string.admin_category_delete_confirm),
                            onClick = onConfirmDelete,
                            modifier = Modifier.weight(0.62f),
                            variant = AppButtonVariant.DESTRUCTIVE,
                            isLoading = state.isSubmitting
                        )
                    }
                }
            }
        }
}

@Preview(name = "Delete Confirm — Light", showBackground = true, widthDp = 360)
@Preview(
    name = "Delete Confirm — Dark",
    showBackground = true,
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AdminCategoryDeleteConfirmPreview() {
    BelongiTheme {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.padding(16.dp)
        ) {
            AdminCategoryDeleteContent(
                state = CategoryDeleteDialogState(
                    category = AdminCategory(id = 3L, name = "Seasonal Gear", isActive = false),
                    isBlocked = false
                ),
                onConfirmDelete = {},
                onDeactivateInstead = {},
                onDismiss = {}
            )
        }
    }
}

@Preview(name = "Delete Blocked (409) — Light", showBackground = true, widthDp = 360)
@Preview(
    name = "Delete Blocked (409) — Dark",
    showBackground = true,
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AdminCategoryDeleteBlockedPreview() {
    BelongiTheme {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.padding(16.dp)
        ) {
            AdminCategoryDeleteContent(
                state = CategoryDeleteDialogState(
                    category = AdminCategory(id = 2L, name = "Electronics", isActive = true),
                    isBlocked = true
                ),
                onConfirmDelete = {},
                onDeactivateInstead = {},
                onDismiss = {}
            )
        }
    }
}
