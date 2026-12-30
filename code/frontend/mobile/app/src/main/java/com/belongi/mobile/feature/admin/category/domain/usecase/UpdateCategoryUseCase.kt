package com.belongi.mobile.feature.admin.category.domain.usecase

import com.belongi.mobile.feature.admin.category.domain.model.AdminCategory
import com.belongi.mobile.feature.admin.category.domain.repository.AdminCategoryRepository
import javax.inject.Inject

class UpdateCategoryUseCase @Inject constructor(
    private val repository: AdminCategoryRepository
) {
    suspend operator fun invoke(
        id: Long,
        name: String,
        description: String,
        parentId: Long?,
        isActive: Boolean
    ): Result<AdminCategory> = repository.updateCategory(
        id = id,
        name = name.trim(),
        description = description.trim().ifEmpty { null },
        parentId = parentId,
        isActive = isActive
    )
}
