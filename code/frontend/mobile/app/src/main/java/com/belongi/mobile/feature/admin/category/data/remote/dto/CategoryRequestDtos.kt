package com.belongi.mobile.feature.admin.category.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateCategoryRequestDto(
    val name: String,
    val description: String? = null,
    val parentId: Long? = null
)

@Serializable
data class UpdateCategoryRequestDto(
    val name: String,
    val description: String? = null,
    val parentId: Long? = null,
    val isActive: Boolean
)

@Serializable
data class UpdateCategoryStatusRequestDto(
    val isActive: Boolean
)
