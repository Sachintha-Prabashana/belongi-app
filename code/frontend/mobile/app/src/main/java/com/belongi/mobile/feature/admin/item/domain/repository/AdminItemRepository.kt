package com.belongi.mobile.feature.admin.item.domain.repository

import com.belongi.mobile.feature.item.domain.model.ItemDetail
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.domain.model.PagedItems

interface AdminItemRepository {

    suspend fun getAdminItemsPage(
        page: Int,
        size: Int,
        type: ItemType? = null,
        status: ItemStatus? = null,
        query: String? = null
    ): Result<PagedItems>

    suspend fun moderateItemStatus(
        id: Long,
        status: ItemStatus
    ): Result<ItemDetail>
}
