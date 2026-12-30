package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

val DEFAULT_SUGGESTED_CITIES = listOf(
    "Colombo 07",
    "Colombo 03",
    "Colombo 01",
    "Nugegoda",
    "Dehiwala",
    "Kandy",
    "Galle"
)

/**
 * Feature-agnostic city/area filter bottom sheet shared by Home and Explore.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLocationFilterSheet(
    selectedCity: String?,
    onSelectCity: (String?) -> Unit,
    onDismiss: () -> Unit,
    suggestedCities: List<String> = DEFAULT_SUGGESTED_CITIES
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surface,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        AppLocationFilterSheetContent(
            selectedCity = selectedCity,
            suggestedCities = suggestedCities,
            onSelectCity = onSelectCity
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AppLocationFilterSheetContent(
    selectedCity: String?,
    suggestedCities: List<String>,
    onSelectCity: (String?) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var customCity by rememberSaveable(selectedCity) { mutableStateOf(selectedCity.orEmpty()) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = stringResource(R.string.location_filter_title),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LocationOptionChip(
                label = stringResource(R.string.location_filter_all),
                isSelected = selectedCity == null,
                onClick = { onSelectCity(null) }
            )
            suggestedCities.forEach { city ->
                LocationOptionChip(
                    label = city,
                    isSelected = selectedCity.equals(city, ignoreCase = true),
                    onClick = { onSelectCity(city) }
                )
            }
        }

        AppTextField(
            value = customCity,
            onValueChange = { customCity = it },
            label = stringResource(R.string.location_filter_custom_label),
            placeholder = stringResource(R.string.report_field_city_placeholder),
            leadingIcon = painterResource(R.drawable.ic_map_pin),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { onSelectCity(customCity.trim().takeIf { it.isNotEmpty() }) }
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AppButton(
                text = stringResource(R.string.location_filter_reset),
                onClick = { onSelectCity(null) },
                variant = AppButtonVariant.SECONDARY,
                modifier = Modifier.weight(1f)
            )
            AppButton(
                text = stringResource(R.string.location_filter_apply),
                onClick = { onSelectCity(customCity.trim().takeIf { it.isNotEmpty() }) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun LocationOptionChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (isSelected) cs.primaryContainer else cs.surfaceVariant
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (isSelected) cs.onPrimaryContainer else cs.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Preview(name = "AppLocationFilterSheet — Light", showBackground = true, widthDp = 390)
@Preview(
    name = "AppLocationFilterSheet — Dark",
    showBackground = true,
    widthDp = 390,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AppLocationFilterSheetPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            AppLocationFilterSheetContent(
                selectedCity = "Colombo 07",
                suggestedCities = DEFAULT_SUGGESTED_CITIES,
                onSelectCity = {}
            )
        }
    }
}
