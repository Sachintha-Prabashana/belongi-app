package com.belongi.mobile.feature.admin.category.presentation

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.feature.admin.category.domain.model.AdminCategory
import com.belongi.mobile.ui.components.AppAlertBanner
import com.belongi.mobile.ui.components.AppBannerVariant
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
import com.belongi.mobile.ui.components.AppTextField
import com.belongi.mobile.ui.theme.BelongiTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCategoryFormSheet(
    state: CategoryFormSheetState,
    onNameChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onParentSelected: (Long?) -> Unit,
    onActiveChanged: (Boolean) -> Unit,
    onSaveClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()

    ModalBottomSheet(
        onDismissRequest = { if (!state.isSaving) onDismiss() },
        sheetState = sheetState,
        containerColor = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surface,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        AdminCategoryFormContent(
            state = state,
            onNameChanged = onNameChanged,
            onDescriptionChanged = onDescriptionChanged,
            onParentSelected = onParentSelected,
            onActiveChanged = onActiveChanged,
            onSaveClick = onSaveClick,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun AdminCategoryFormContent(
    state: CategoryFormSheetState,
    onNameChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onParentSelected: (Long?) -> Unit,
    onActiveChanged: (Boolean) -> Unit,
    onSaveClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    var parentMenuExpanded by remember { mutableStateOf(false) }

    val selectedParentLabel = state.parentId?.let { id ->
        state.availableParents.firstOrNull { it.id == id }?.name
    } ?: stringResource(R.string.admin_category_field_parent_none)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
            // Centered title with balanced close button (no endpoint subtitle per design review)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.size(40.dp))
                Text(
                    text = stringResource(
                        if (state.isEditing) {
                            R.string.admin_category_sheet_edit_title
                        } else {
                            R.string.admin_category_sheet_add_title
                        }
                    ),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                IconButton(
                    onClick = onDismiss,
                    enabled = !state.isSaving,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_x),
                        contentDescription = stringResource(R.string.cd_close_sheet),
                        modifier = Modifier.size(20.dp),
                        tint = colorScheme.onSurfaceVariant
                    )
                }
            }

            if (state.formErrorRes != null) {
                AppAlertBanner(
                    message = stringResource(state.formErrorRes),
                    variant = AppBannerVariant.ERROR
                )
            }

            AppTextField(
                value = state.name,
                onValueChange = onNameChanged,
                label = stringResource(R.string.admin_category_field_name_label),
                placeholder = stringResource(R.string.admin_category_field_name_placeholder),
                leadingIcon = painterResource(R.drawable.ic_tag),
                supportingText = stringResource(R.string.admin_category_field_name_helper),
                errorMessage = state.nameErrorRes?.let { stringResource(it) },
                enabled = !state.isSaving
            )

            AppTextField(
                value = state.description,
                onValueChange = onDescriptionChanged,
                label = stringResource(R.string.admin_category_field_description_label),
                placeholder = stringResource(R.string.admin_category_field_description_placeholder),
                errorMessage = state.descriptionErrorRes?.let { stringResource(it) },
                enabled = !state.isSaving,
                singleLine = false
            )

            // Parent category picker (null = Top-level parent)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.admin_category_field_parent_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = colorScheme.onSurface
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clickable(
                                enabled = !state.isSaving,
                                role = Role.DropdownList,
                                onClick = { parentMenuExpanded = true }
                            ),
                        shape = MaterialTheme.shapes.small,
                        color = if (isDark) colorScheme.surfaceContainer else colorScheme.background,
                        border = BorderStroke(1.dp, colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_folder_tree),
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                                tint = colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = selectedParentLabel,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorScheme.onSurface,
                                maxLines = 1
                            )
                            Icon(
                                painter = painterResource(R.drawable.ic_chevron_down),
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                                tint = colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = parentMenuExpanded,
                        onDismissRequest = { parentMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.admin_category_field_parent_none)) },
                            onClick = {
                                onParentSelected(null)
                                parentMenuExpanded = false
                            }
                        )
                        state.availableParents.forEach { parent ->
                            DropdownMenuItem(
                                text = { Text(parent.name) },
                                onClick = {
                                    onParentSelected(parent.id)
                                    parentMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                Text(
                    text = stringResource(R.string.admin_category_field_parent_helper),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )
            }

            if (state.isEditing) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small,
                    color = if (isDark) colorScheme.surfaceContainer else colorScheme.background,
                    border = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.admin_category_field_active_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.admin_category_field_active_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.isActive,
                            onCheckedChange = onActiveChanged,
                            enabled = !state.isSaving
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppButton(
                    text = stringResource(R.string.admin_category_sheet_cancel),
                    onClick = onDismiss,
                    modifier = Modifier.weight(0.4f),
                    variant = AppButtonVariant.SECONDARY,
                    enabled = !state.isSaving
                )
                AppButton(
                    text = stringResource(R.string.admin_category_sheet_save),
                    onClick = onSaveClick,
                    modifier = Modifier.weight(0.6f),
                    variant = AppButtonVariant.PRIMARY,
                    leadingIcon = painterResource(R.drawable.ic_check),
                    isLoading = state.isSaving
                )
            }
        }
}

@Preview(name = "Add Category — Light", showBackground = true, widthDp = 390)
@Preview(
    name = "Add Category — Dark",
    showBackground = true,
    widthDp = 390,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AdminCategoryFormAddPreview() {
    val sampleParents = listOf(
        AdminCategory(id = 1L, name = "Wallets & Purses", isActive = true),
        AdminCategory(id = 2L, name = "Electronics", isActive = true)
    )
    BelongiTheme {
        val isDark = isSystemInDarkTheme()
        Surface(
            color = if (isDark) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.extraLarge
        ) {
            AdminCategoryFormContent(
                state = CategoryFormSheetState(
                    name = "",
                    description = "",
                    parentId = null,
                    availableParents = sampleParents
                ),
                onNameChanged = {},
                onDescriptionChanged = {},
                onParentSelected = {},
                onActiveChanged = {},
                onSaveClick = {},
                onDismiss = {}
            )
        }
    }
}

@Preview(name = "Edit Category — Light", showBackground = true, widthDp = 390)
@Preview(
    name = "Edit Category — Dark",
    showBackground = true,
    widthDp = 390,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AdminCategoryFormEditPreview() {
    val sampleParents = listOf(
        AdminCategory(id = 1L, name = "Wallets & Purses", isActive = true),
        AdminCategory(id = 2L, name = "Electronics", isActive = true)
    )
    BelongiTheme {
        val isDark = isSystemInDarkTheme()
        Surface(
            color = if (isDark) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.extraLarge
        ) {
            AdminCategoryFormContent(
                state = CategoryFormSheetState(
                    editingCategoryId = 11L,
                    name = "Leather & Bifold Wallets",
                    description = "Foldable leather wallets and slim cardholders",
                    parentId = 1L,
                    isActive = true,
                    availableParents = sampleParents
                ),
                onNameChanged = {},
                onDescriptionChanged = {},
                onParentSelected = {},
                onActiveChanged = {},
                onSaveClick = {},
                onDismiss = {}
            )
        }
    }
}
