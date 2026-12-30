package com.belongi.mobile.feature.category.domain.usecase

import com.belongi.mobile.feature.category.domain.model.CategoryNode
import com.belongi.mobile.feature.category.domain.repository.CategoryRepository
import javax.inject.Inject

class GetActiveCategoryTreeUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(forceRefresh: Boolean = false): Result<List<CategoryNode>> =
        repository.getActiveCategoryTree(forceRefresh = forceRefresh)
}
