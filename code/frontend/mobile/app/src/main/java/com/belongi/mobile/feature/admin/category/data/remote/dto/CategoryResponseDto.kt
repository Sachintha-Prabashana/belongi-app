package com.belongi.mobile.feature.admin.category.data.remote.dto

import com.belongi.mobile.feature.admin.category.domain.model.AdminCategory
import kotlinx.serialization.Serializable

@Serializable
data class CategoryResponseDto(
    val id: Long,
    val name: String,
    val description: String? = null,
    val parentId: Long? = null,
    val parentName: String? = null,
    val isActive: Boolean = true,
    val createdAt: String? = null,
    val updatedAt: String? = null
) {
    fun toDomain(): AdminCategory = AdminCategory(
        id = id,
        name = name,
        description = description,
        parentId = parentId,
        parentName = parentName,
        isActive = isActive,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
