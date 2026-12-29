package com.belongi.mobile.feature.admin.category.data.remote.dto

import com.belongi.mobile.feature.admin.category.domain.model.AdminCategoryNode
import com.belongi.mobile.feature.admin.category.domain.model.AdminCategoryPage
import kotlinx.serialization.Serializable

@Serializable
data class AdminCategoryNodeResponseDto(
    val category: CategoryResponseDto,
    val subcategories: List<CategoryResponseDto> = emptyList()
) {
    fun toDomain(): AdminCategoryNode = AdminCategoryNode(
        category = category.toDomain(),
        subcategories = subcategories.map { it.toDomain() }
    )
}

@Serializable
data class PagedAdminCategoryNodesDto(
    val content: List<AdminCategoryNodeResponseDto> = emptyList(),
    val page: Int = 0,
    val size: Int = 10,
    val totalElements: Long = 0L,
    val totalPages: Int = 0,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false
)

@Serializable
data class AdminCategoryPageResponseDto(
    val page: PagedAdminCategoryNodesDto,
    val totalCategories: Long = 0L,
    val activeCategories: Long = 0L,
    val inactiveCategories: Long = 0L
) {
    fun toDomain(): AdminCategoryPage = AdminCategoryPage(
        nodes = page.content.map { it.toDomain() },
        page = page.page,
        size = page.size,
        totalElements = page.totalElements,
        totalPages = page.totalPages,
        hasNext = page.hasNext,
        totalCategoriesCount = totalCategories.toInt(),
        activeCategoriesCount = activeCategories.toInt(),
        inactiveCategoriesCount = inactiveCategories.toInt()
    )
}
