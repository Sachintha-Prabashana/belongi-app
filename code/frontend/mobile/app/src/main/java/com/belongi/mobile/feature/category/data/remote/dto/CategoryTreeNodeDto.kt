package com.belongi.mobile.feature.category.data.remote.dto

import com.belongi.mobile.feature.category.domain.model.CategoryNode
import kotlinx.serialization.Serializable

@Serializable
data class CategoryTreeNodeDto(
    val id: Long,
    val name: String,
    val description: String? = null,
    val parentId: Long? = null,
    val subcategories: List<CategoryTreeNodeDto> = emptyList()
) {
    fun toDomain(): CategoryNode = CategoryNode(
        id = id,
        name = name,
        description = description,
        parentId = parentId,
        subcategories = subcategories.map { it.toDomain() }
    )
}
