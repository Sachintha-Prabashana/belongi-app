package com.belongi.mobile.feature.admin.category.domain.usecase

import com.belongi.mobile.feature.admin.category.domain.model.AdminCategory
import com.belongi.mobile.feature.admin.category.domain.repository.AdminCategoryRepository
import javax.inject.Inject

class CreateCategoryUseCase @Inject constructor(
    private val repository: AdminCategoryRepository
) {
    suspend operator fun invoke(
        name: String,
        description: String,
        parentId: Long?
    ): Result<AdminCategory> = repository.createCategory(
        name = name.trim(),
        description = description.trim().ifEmpty { null },
        parentId = parentId
    )
}
