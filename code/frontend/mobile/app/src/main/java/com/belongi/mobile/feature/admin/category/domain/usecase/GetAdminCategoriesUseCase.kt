package com.belongi.mobile.feature.admin.category.domain.usecase

import com.belongi.mobile.feature.admin.category.domain.model.AdminCategoryPage
import com.belongi.mobile.feature.admin.category.domain.repository.AdminCategoryRepository
import javax.inject.Inject

class GetAdminCategoriesUseCase @Inject constructor(
    private val repository: AdminCategoryRepository
) {
    suspend operator fun invoke(
        page: Int = 0,
        size: Int = DEFAULT_PAGE_SIZE,
        active: Boolean? = null,
        rootOnly: Boolean = false,
        query: String? = null
    ): Result<AdminCategoryPage> = repository.getAdminCategoriesPage(
        page = page,
        size = size,
        active = active,
        rootOnly = rootOnly,
        query = query
    )

    companion object {
        const val DEFAULT_PAGE_SIZE = 10
    }
}
