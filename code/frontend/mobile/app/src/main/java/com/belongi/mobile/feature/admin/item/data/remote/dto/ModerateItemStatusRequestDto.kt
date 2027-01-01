package com.belongi.mobile.feature.admin.item.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ModerateItemStatusRequestDto(
    val status: String
)
