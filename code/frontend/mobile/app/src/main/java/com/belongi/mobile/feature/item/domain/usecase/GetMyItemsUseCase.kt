package com.belongi.mobile.feature.item.domain.usecase

import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.domain.model.MyItemsPage
import com.belongi.mobile.feature.item.domain.repository.ItemRepository
import javax.inject.Inject

class GetMyItemsUseCase @Inject constructor(
    private val repository: ItemRepository
) {
    suspend operator fun invoke(
        page: Int,
        size: Int = DEFAULT_PAGE_SIZE,
        type: ItemType? = null,
        status: ItemStatus? = null
    ): Result<MyItemsPage> = repository.getMyItems(
        page = page,
        size = size,
        type = type,
        status = status
    )

    companion object {
        const val DEFAULT_PAGE_SIZE = 10
    }
}
