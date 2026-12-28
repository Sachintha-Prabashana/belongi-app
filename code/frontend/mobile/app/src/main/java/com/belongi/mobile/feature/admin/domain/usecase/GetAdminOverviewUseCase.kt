package com.belongi.mobile.feature.admin.domain.usecase

import com.belongi.mobile.feature.admin.domain.model.AdminAttentionItem
import com.belongi.mobile.feature.admin.domain.model.AdminAttentionType
import com.belongi.mobile.feature.admin.domain.model.AdminKpiMetric
import com.belongi.mobile.feature.admin.domain.model.AdminKpiType
import com.belongi.mobile.feature.admin.domain.model.AdminOverviewSummary
import com.belongi.mobile.feature.admin.domain.model.AdminWeeklyActivityPoint
import com.belongi.mobile.feature.admin.domain.model.DayOfWeekShort
import javax.inject.Inject

class GetAdminOverviewUseCase @Inject constructor() {

    operator fun invoke(): AdminOverviewSummary = AdminOverviewSummary(
        totalCategoriesCount = 12,
        pendingClaimsCount = 7,
        kpis = listOf(
            AdminKpiMetric(AdminKpiType.OPEN_ITEMS, formattedValue = "148"),
            AdminKpiMetric(AdminKpiType.RECOVERY_RATE, formattedValue = "84%"),
            AdminKpiMetric(AdminKpiType.PENDING_CLAIMS, formattedValue = "7"),
            AdminKpiMetric(AdminKpiType.CATEGORIES, formattedValue = "12")
        ),
        weeklyActivity = listOf(
            AdminWeeklyActivityPoint(DayOfWeekShort.MON, reportedRatio = 0.22f, recoveredRatio = 0.34f),
            AdminWeeklyActivityPoint(DayOfWeekShort.TUE, reportedRatio = 0.24f, recoveredRatio = 0.48f),
            AdminWeeklyActivityPoint(DayOfWeekShort.WED, reportedRatio = 0.20f, recoveredRatio = 0.40f),
            AdminWeeklyActivityPoint(DayOfWeekShort.THU, reportedRatio = 0.24f, recoveredRatio = 0.62f),
            AdminWeeklyActivityPoint(DayOfWeekShort.FRI, reportedRatio = 0.22f, recoveredRatio = 0.54f),
            AdminWeeklyActivityPoint(DayOfWeekShort.SAT, reportedRatio = 0.24f, recoveredRatio = 0.70f),
            AdminWeeklyActivityPoint(DayOfWeekShort.SUN, reportedRatio = 0.18f, recoveredRatio = 0.50f)
        ),
        attentionQueue = listOf(
            AdminAttentionItem(id = "CL-1042", type = AdminAttentionType.DISPUTED_CLAIM),
            AdminAttentionItem(id = "IT-889", type = AdminAttentionType.FLAGGED_ITEM)
        )
    )
}
