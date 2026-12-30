package com.belongi.mobile.feature.admin.presentation.overview

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.belongi.mobile.R
import com.belongi.mobile.feature.admin.domain.model.AdminAttentionItem
import com.belongi.mobile.feature.admin.domain.model.AdminAttentionType
import com.belongi.mobile.feature.admin.domain.model.AdminKpiMetric
import com.belongi.mobile.feature.admin.domain.model.AdminKpiType
import com.belongi.mobile.feature.admin.domain.model.AdminOverviewSummary
import com.belongi.mobile.feature.admin.domain.model.AdminWeeklyActivityPoint
import com.belongi.mobile.feature.admin.domain.model.DayOfWeekShort

enum class AdminAccentTone { PRIMARY, SUCCESS, WARNING, ERROR }

data class AdminKpiUiModel(
    @param:StringRes val labelRes: Int,
    val value: String,
    @param:StringRes val deltaRes: Int,
    @param:DrawableRes val iconRes: Int,
    val tone: AdminAccentTone
)

data class AdminWeeklyBarUiModel(
    @param:StringRes val dayLabelRes: Int,
    val reportedFraction: Float,
    val recoveredFraction: Float
)

data class AdminAttentionUiModel(
    @param:StringRes val titleRes: Int,
    @param:StringRes val metaRes: Int,
    @param:StringRes val badgeRes: Int,
    val tone: AdminAccentTone
)

data class AdminOverviewUiModel(
    val kpis: List<AdminKpiUiModel> = emptyList(),
    val weeklyBars: List<AdminWeeklyBarUiModel> = emptyList(),
    val attentionItems: List<AdminAttentionUiModel> = emptyList()
)

fun AdminOverviewSummary.toUiModel(): AdminOverviewUiModel = AdminOverviewUiModel(
    kpis = kpis.map { it.toUiModel() },
    weeklyBars = weeklyActivity.map { it.toUiModel() },
    attentionItems = attentionQueue.map { it.toUiModel() }
)

private fun AdminKpiMetric.toUiModel(): AdminKpiUiModel = when (type) {
    AdminKpiType.OPEN_ITEMS -> AdminKpiUiModel(
        labelRes = R.string.admin_kpi_open_items_label,
        value = formattedValue,
        deltaRes = R.string.admin_kpi_open_items_delta,
        iconRes = R.drawable.ic_package_search,
        tone = AdminAccentTone.PRIMARY
    )
    AdminKpiType.RECOVERY_RATE -> AdminKpiUiModel(
        labelRes = R.string.admin_kpi_recovery_label,
        value = formattedValue,
        deltaRes = R.string.admin_kpi_recovery_delta,
        iconRes = R.drawable.ic_circle_check,
        tone = AdminAccentTone.SUCCESS
    )
    AdminKpiType.PENDING_CLAIMS -> AdminKpiUiModel(
        labelRes = R.string.admin_kpi_claims_label,
        value = formattedValue,
        deltaRes = R.string.admin_kpi_claims_delta,
        iconRes = R.drawable.ic_circle_alert,
        tone = AdminAccentTone.WARNING
    )
    AdminKpiType.CATEGORIES -> AdminKpiUiModel(
        labelRes = R.string.admin_kpi_categories_label,
        value = formattedValue,
        deltaRes = R.string.admin_kpi_categories_delta,
        iconRes = R.drawable.ic_folder_tree,
        tone = AdminAccentTone.PRIMARY
    )
}

private fun AdminWeeklyActivityPoint.toUiModel(): AdminWeeklyBarUiModel = AdminWeeklyBarUiModel(
    dayLabelRes = when (day) {
        DayOfWeekShort.MON -> R.string.admin_day_mon
        DayOfWeekShort.TUE -> R.string.admin_day_tue
        DayOfWeekShort.WED -> R.string.admin_day_wed
        DayOfWeekShort.THU -> R.string.admin_day_thu
        DayOfWeekShort.FRI -> R.string.admin_day_fri
        DayOfWeekShort.SAT -> R.string.admin_day_sat
        DayOfWeekShort.SUN -> R.string.admin_day_sun
    },
    reportedFraction = reportedRatio,
    recoveredFraction = recoveredRatio
)

private fun AdminAttentionItem.toUiModel(): AdminAttentionUiModel = when (type) {
    AdminAttentionType.DISPUTED_CLAIM -> AdminAttentionUiModel(
        titleRes = R.string.admin_queue_item_1_title,
        metaRes = R.string.admin_queue_item_1_meta,
        badgeRes = R.string.admin_badge_review,
        tone = AdminAccentTone.WARNING
    )
    AdminAttentionType.FLAGGED_ITEM -> AdminAttentionUiModel(
        titleRes = R.string.admin_queue_item_2_title,
        metaRes = R.string.admin_queue_item_2_meta,
        badgeRes = R.string.admin_badge_flagged,
        tone = AdminAccentTone.ERROR
    )
}
