package com.belongi.mobile.feature.user.presentation.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.belongi.mobile.R

enum class UserDestination(
    val routeKey: String,
    @param:StringRes val labelRes: Int,
    @param:StringRes val topTitleRes: Int,
    @param:StringRes val topSubtitleRes: Int,
    @param:DrawableRes val iconRes: Int,
    val isLeadingSlot: Boolean
) {
    HOME(
        routeKey = "user_home",
        labelRes = R.string.user_tab_home,
        topTitleRes = R.string.app_name,
        topSubtitleRes = R.string.user_home_subtitle,
        iconRes = R.drawable.ic_house,
        isLeadingSlot = true
    ),
    SEARCH(
        routeKey = "user_search",
        labelRes = R.string.user_tab_search,
        topTitleRes = R.string.user_explore_top_title,
        topSubtitleRes = R.string.user_explore_top_subtitle,
        iconRes = R.drawable.ic_search,
        isLeadingSlot = true
    ),
    CHAT(
        routeKey = "user_chat",
        labelRes = R.string.user_tab_chat,
        topTitleRes = R.string.user_chat_top_title,
        topSubtitleRes = R.string.user_chat_top_subtitle,
        iconRes = R.drawable.ic_message_circle,
        isLeadingSlot = false
    ),
    PROFILE(
        routeKey = "user_profile",
        labelRes = R.string.user_tab_profile,
        topTitleRes = R.string.user_profile_top_title,
        topSubtitleRes = R.string.user_profile_top_subtitle,
        iconRes = R.drawable.ic_user_round,
        isLeadingSlot = false
    );

    companion object {
        val leadingTabs: List<UserDestination> = entries.filter { it.isLeadingSlot }
        val trailingTabs: List<UserDestination> = entries.filter { !it.isLeadingSlot }
        fun fromRouteKey(key: String): UserDestination? = entries.firstOrNull { it.routeKey == key }
    }
}
