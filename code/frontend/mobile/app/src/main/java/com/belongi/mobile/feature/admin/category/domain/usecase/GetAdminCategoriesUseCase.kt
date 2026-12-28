package com.belongi.mobile.feature.admin.category.domain.usecase

import com.belongi.mobile.feature.admin.category.domain.model.AdminCategory
import com.belongi.mobile.feature.admin.category.domain.repository.AdminCategoryRepository
import javax.inject.Inject

class GetAdminCategoriesUseCase @Inject constructor(
    private val repository: AdminCategoryRepository
) {
    suspend operator fun invoke(active: Boolean? = null): Result<List<AdminCategory>> =
        repository.getAllCategories(active)
}
