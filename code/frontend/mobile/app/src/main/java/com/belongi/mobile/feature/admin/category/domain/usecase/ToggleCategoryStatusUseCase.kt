package com.belongi.mobile.feature.admin.category.domain.usecase

import com.belongi.mobile.feature.admin.category.domain.model.AdminCategory
import com.belongi.mobile.feature.admin.category.domain.repository.AdminCategoryRepository
import javax.inject.Inject

class ToggleCategoryStatusUseCase @Inject constructor(
    private val repository: AdminCategoryRepository
) {
    suspend operator fun invoke(
        id: Long,
        isActive: Boolean
    ): Result<AdminCategory> = repository.updateCategoryStatus(id = id, isActive = isActive)
}
