package com.belongi.mobile.feature.category.domain.model

data class CategoryNode(
    val id: Long,
    val name: String,
    val description: String? = null,
    val parentId: Long? = null,
    val subcategories: List<CategoryNode> = emptyList()
) {
    val isRoot: Boolean
        get() = parentId == null
}
