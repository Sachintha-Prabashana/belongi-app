package com.belongi.mobile.feature.admin.category.domain.model

enum class CategoryFilter {
    ALL,
    ACTIVE,
    INACTIVE,
    ROOT_ONLY
}

data class AdminCategory(
    val id: Long,
    val name: String,
    val description: String? = null,
    val parentId: Long? = null,
    val parentName: String? = null,
    val isActive: Boolean = true,
    val createdAt: String? = null,
    val updatedAt: String? = null
) {
    val isRoot: Boolean get() = parentId == null
}

data class AdminCategoryNode(
    val category: AdminCategory,
    val subcategories: List<AdminCategory> = emptyList()
)

data class AdminCategoryPage(
    val nodes: List<AdminCategoryNode>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
    val hasNext: Boolean,
    val totalCategoriesCount: Int,
    val activeCategoriesCount: Int,
    val inactiveCategoriesCount: Int
)
