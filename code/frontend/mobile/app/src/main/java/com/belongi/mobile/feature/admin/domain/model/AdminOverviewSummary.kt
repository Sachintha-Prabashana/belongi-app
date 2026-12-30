package com.belongi.mobile.feature.admin.domain.model

enum class DayOfWeekShort {
    MON, TUE, WED, THU, FRI, SAT, SUN
}

enum class AdminKpiType {
    OPEN_ITEMS,
    RECOVERY_RATE,
    PENDING_CLAIMS,
    CATEGORIES
}

enum class AdminAttentionType {
    DISPUTED_CLAIM,
    FLAGGED_ITEM
}

data class AdminKpiMetric(
    val type: AdminKpiType,
    val formattedValue: String
)

data class AdminWeeklyActivityPoint(
    val day: DayOfWeekShort,
    val reportedRatio: Float,
    val recoveredRatio: Float
)

data class AdminAttentionItem(
    val id: String,
    val type: AdminAttentionType
)

data class AdminOverviewSummary(
    val totalCategoriesCount: Int,
    val pendingClaimsCount: Int,
    val kpis: List<AdminKpiMetric>,
    val weeklyActivity: List<AdminWeeklyActivityPoint>,
    val attentionQueue: List<AdminAttentionItem>
)
