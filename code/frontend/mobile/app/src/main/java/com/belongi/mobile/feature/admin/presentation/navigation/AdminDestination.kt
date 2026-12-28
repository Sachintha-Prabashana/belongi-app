package com.belongi.mobile.feature.admin.presentation.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.belongi.mobile.R

enum class AdminDrawerGroup(@param:StringRes val titleRes: Int) {
    OPERATIONS(R.string.admin_drawer_group_operations),
    COMMUNITY(R.string.admin_drawer_group_community),
    WORKSPACE(R.string.admin_drawer_group_workspace)
}

enum class AdminDestination(
    val routeKey: String,
    @param:StringRes val labelRes: Int,
    @param:StringRes val topBarTitleRes: Int,
    @param:StringRes val topBarSubtitleRes: Int,
    @param:DrawableRes val iconRes: Int,
    val drawerGroup: AdminDrawerGroup,
    val isBottomTab: Boolean
) {
    OVERVIEW(
        routeKey = "admin_overview",
        labelRes = R.string.admin_tab_overview,
        topBarTitleRes = R.string.admin_overview_top_title,
        topBarSubtitleRes = R.string.admin_overview_top_subtitle,
        iconRes = R.drawable.ic_layout_dashboard,
        drawerGroup = AdminDrawerGroup.OPERATIONS,
        isBottomTab = true
    ),
    CATEGORIES(
        routeKey = "admin_categories",
        labelRes = R.string.admin_tab_categories,
        topBarTitleRes = R.string.admin_categories_top_title,
        topBarSubtitleRes = R.string.admin_categories_top_subtitle,
        iconRes = R.drawable.ic_folder_tree,
        drawerGroup = AdminDrawerGroup.OPERATIONS,
        isBottomTab = true
    ),
    ITEMS(
        routeKey = "admin_items",
        labelRes = R.string.admin_tab_items,
        topBarTitleRes = R.string.admin_items_top_title,
        topBarSubtitleRes = R.string.admin_items_top_subtitle,
        iconRes = R.drawable.ic_package_search,
        drawerGroup = AdminDrawerGroup.OPERATIONS,
        isBottomTab = true
    ),
    CLAIMS(
        routeKey = "admin_claims",
        labelRes = R.string.admin_tab_claims,
        topBarTitleRes = R.string.admin_claims_top_title,
        topBarSubtitleRes = R.string.admin_claims_top_subtitle,
        iconRes = R.drawable.ic_shield_check,
        drawerGroup = AdminDrawerGroup.OPERATIONS,
        isBottomTab = true
    ),
    USERS(
        routeKey = "admin_users",
        labelRes = R.string.admin_drawer_users,
        topBarTitleRes = R.string.admin_users_top_title,
        topBarSubtitleRes = R.string.admin_users_top_subtitle,
        iconRes = R.drawable.ic_users,
        drawerGroup = AdminDrawerGroup.COMMUNITY,
        isBottomTab = false
    ),
    BROADCAST(
        routeKey = "admin_broadcast",
        labelRes = R.string.admin_drawer_broadcast,
        topBarTitleRes = R.string.admin_drawer_broadcast,
        topBarSubtitleRes = R.string.admin_section_coming_next_subtitle,
        iconRes = R.drawable.ic_megaphone,
        drawerGroup = AdminDrawerGroup.COMMUNITY,
        isBottomTab = false
    ),
    MODERATION_LOG(
        routeKey = "admin_moderation_log",
        labelRes = R.string.admin_drawer_moderation_log,
        topBarTitleRes = R.string.admin_drawer_moderation_log,
        topBarSubtitleRes = R.string.admin_section_coming_next_subtitle,
        iconRes = R.drawable.ic_history,
        drawerGroup = AdminDrawerGroup.COMMUNITY,
        isBottomTab = false
    ),
    SETTINGS(
        routeKey = "admin_settings",
        labelRes = R.string.admin_drawer_settings,
        topBarTitleRes = R.string.admin_drawer_settings,
        topBarSubtitleRes = R.string.admin_section_coming_next_subtitle,
        iconRes = R.drawable.ic_settings,
        drawerGroup = AdminDrawerGroup.WORKSPACE,
        isBottomTab = false
    );

    companion object {
        const val ACTION_SWITCH_TO_USER_VIEW = "action_switch_to_user_view"
        val bottomTabs: List<AdminDestination> = entries.filter { it.isBottomTab }
        fun fromRouteKey(key: String): AdminDestination? = entries.firstOrNull { it.routeKey == key }
    }
}
