package com.belongi.mobile.feature.admin.category.domain.repository

import com.belongi.mobile.feature.admin.category.domain.model.AdminCategory
import com.belongi.mobile.feature.admin.category.domain.model.CategoryFailure

interface AdminCategoryRepository {
    suspend fun getAllCategories(active: Boolean? = null): Result<List<AdminCategory>>
    suspend fun createCategory(
        name: String,
        description: String?,
        parentId: Long?
    ): Result<AdminCategory>

    suspend fun updateCategory(
        id: Long,
        name: String,
        description: String?,
        parentId: Long?,
        isActive: Boolean
    ): Result<AdminCategory>

    suspend fun updateCategoryStatus(
        id: Long,
        isActive: Boolean
    ): Result<AdminCategory>

    suspend fun deleteCategory(id: Long): Result<Unit>
}

class CategoryDomainException(val failure: CategoryFailure) : Exception(failure.name)
