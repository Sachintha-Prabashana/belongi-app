package com.belongi.mobile.feature.admin.item.domain.usecase

import com.belongi.mobile.feature.admin.item.domain.repository.AdminItemRepository
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.domain.model.PagedItems
import javax.inject.Inject

class GetAdminItemsPageUseCase @Inject constructor(
    private val repository: AdminItemRepository
) {
    suspend operator fun invoke(
        page: Int,
        size: Int = DEFAULT_PAGE_SIZE,
        type: ItemType? = null,
        status: ItemStatus? = null,
        query: String? = null
    ): Result<PagedItems> = repository.getAdminItemsPage(
        page = page,
        size = size,
        type = type,
        status = status,
        query = query
    )

    companion object {
        const val DEFAULT_PAGE_SIZE = 10
    }
}
