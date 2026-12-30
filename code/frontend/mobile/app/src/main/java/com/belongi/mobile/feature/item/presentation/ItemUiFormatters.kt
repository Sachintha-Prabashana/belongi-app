package com.belongi.mobile.feature.item.presentation

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.belongi.mobile.R
import com.belongi.mobile.feature.item.domain.model.ItemFailure
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemType
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class PillVisualStyle(
    val label: String,
    val containerColor: Color,
    val contentColor: Color
)

@Composable
fun ItemType.toPillStyle(): PillVisualStyle {
    val cs = MaterialTheme.colorScheme
    return when (this) {
        ItemType.LOST -> PillVisualStyle(
            label = stringResource(R.string.item_badge_lost),
            containerColor = cs.errorContainer,
            contentColor = cs.onErrorContainer
        )
        ItemType.FOUND -> PillVisualStyle(
            label = stringResource(R.string.item_badge_found),
            containerColor = cs.secondaryContainer,
            contentColor = cs.onSecondaryContainer
        )
    }
}

@Composable
fun ItemStatus.toPillStyle(): PillVisualStyle {
    val cs = MaterialTheme.colorScheme
    return when (this) {
        ItemStatus.OPEN -> PillVisualStyle(
            label = stringResource(R.string.item_badge_open),
            containerColor = cs.primaryContainer,
            contentColor = cs.onPrimaryContainer
        )
        ItemStatus.CLOSED -> PillVisualStyle(
            label = stringResource(R.string.item_badge_closed),
            containerColor = cs.surfaceVariant,
            contentColor = cs.onSurfaceVariant
        )
        ItemStatus.RESOLVED -> PillVisualStyle(
            label = stringResource(R.string.item_badge_resolved),
            containerColor = cs.secondaryContainer,
            contentColor = cs.onSecondaryContainer
        )
        ItemStatus.REMOVED -> PillVisualStyle(
            label = stringResource(R.string.item_badge_removed),
            containerColor = cs.errorContainer,
            contentColor = cs.onErrorContainer
        )
    }
}

@StringRes
fun ItemFailure.toMessageRes(): Int = when (this) {
    ItemFailure.CONFIGURATION -> R.string.login_error_configuration
    ItemFailure.NETWORK -> R.string.login_error_network
    ItemFailure.UNAUTHORIZED -> R.string.admin_category_error_unauthorized
    ItemFailure.FORBIDDEN -> R.string.item_error_forbidden
    ItemFailure.NOT_FOUND -> R.string.item_error_not_found
    ItemFailure.INACTIVE_CATEGORY -> R.string.item_error_inactive_category
    ItemFailure.PHOTO_MAX_COUNT_EXCEEDED -> R.string.item_error_photo_max_count
    ItemFailure.PHOTO_INVALID_FORMAT -> R.string.item_error_photo_invalid_format
    ItemFailure.PHOTO_TOO_LARGE -> R.string.item_error_photo_too_large
    ItemFailure.PHOTO_READ_FAILED -> R.string.item_error_photo_read_failed
    ItemFailure.MEDIA_STORAGE -> R.string.item_error_media_storage
    ItemFailure.INVALID_INPUT -> R.string.register_error_invalid_input
    ItemFailure.SERVER -> R.string.login_error_server
}

private val DISPLAY_DATE_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)

fun LocalDate.toDisplayDate(): String = format(DISPLAY_DATE_FORMATTER)

fun formatRawDateLabel(rawIsoDate: String): String =
    runCatching { LocalDate.parse(rawIsoDate).format(DISPLAY_DATE_FORMATTER) }
        .getOrDefault(rawIsoDate)

@Composable
fun rememberRelativeTimeLabel(
    createdAtIso: String?,
    fallbackEventDate: String
): String {
    if (createdAtIso.isNullOrBlank()) {
        return formatRawDateLabel(fallbackEventDate)
    }
    val instant = runCatching { Instant.parse(createdAtIso) }.getOrNull()
        ?: return formatRawDateLabel(fallbackEventDate)

    val now = Instant.now()
    val duration = Duration.between(instant, now)
    val minutes = duration.toMinutes()
    val hours = duration.toHours()
    val days = duration.toDays()

    return when {
        minutes < 1 -> stringResource(R.string.item_time_just_now)
        minutes < 60 -> stringResource(R.string.item_time_minutes_ago, minutes.toInt())
        hours < 24 -> stringResource(R.string.item_time_hours_ago, hours.toInt())
        days == 1L -> stringResource(R.string.item_time_yesterday)
        days in 2L..6L -> stringResource(R.string.item_time_days_ago, days.toInt())
        else -> instant.atZone(ZoneId.systemDefault()).toLocalDate().toDisplayDate()
    }
}
