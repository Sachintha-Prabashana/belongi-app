package com.belongi.mobile.feature.item.domain.usecase

import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.domain.model.PagedItems
import com.belongi.mobile.feature.item.domain.repository.ItemRepository
import javax.inject.Inject

class GetExploreItemsUseCase @Inject constructor(
    private val repository: ItemRepository
) {
    suspend operator fun invoke(
        page: Int,
        size: Int = DEFAULT_PAGE_SIZE,
        type: ItemType? = null,
        categoryId: Long? = null,
        city: String? = null,
        query: String? = null
    ): Result<PagedItems> = repository.getItemsFeed(
        page = page,
        size = size,
        type = type,
        categoryId = categoryId,
        city = city,
        query = query
    )

    companion object {
        const val DEFAULT_PAGE_SIZE = 10
    }
}
