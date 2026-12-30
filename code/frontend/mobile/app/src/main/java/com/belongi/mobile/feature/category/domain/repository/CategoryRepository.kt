package com.belongi.mobile.feature.category.domain.repository

import com.belongi.mobile.feature.category.domain.model.CategoryNode

interface CategoryRepository {
    suspend fun getActiveCategoryTree(forceRefresh: Boolean = false): Result<List<CategoryNode>>
}
