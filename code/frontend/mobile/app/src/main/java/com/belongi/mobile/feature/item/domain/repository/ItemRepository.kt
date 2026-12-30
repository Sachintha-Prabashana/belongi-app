package com.belongi.mobile.feature.item.domain.repository

import com.belongi.mobile.feature.item.domain.model.CreateItemDraft
import com.belongi.mobile.feature.item.domain.model.ItemDetail
import com.belongi.mobile.feature.item.domain.model.ItemImage
import com.belongi.mobile.feature.item.domain.model.ItemStats
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.domain.model.MyItemsPage
import com.belongi.mobile.feature.item.domain.model.PagedItems
import com.belongi.mobile.feature.item.domain.model.UpdateItemDraft

interface ItemRepository {

    suspend fun validateLocalImages(
        localUriStrings: List<String>,
        maxAllowedCount: Int = MAX_ITEM_PHOTOS
    ): Result<Unit>

    suspend fun createItem(draft: CreateItemDraft): Result<ItemDetail>

    suspend fun uploadItemImages(
        itemId: Long,
        localUriStrings: List<String>
    ): Result<List<ItemImage>>

    suspend fun deleteItemImage(
        itemId: Long,
        imageId: Long
    ): Result<Unit>

    suspend fun getItemsFeed(
        page: Int,
        size: Int,
        type: ItemType? = null,
        categoryId: Long? = null,
        city: String? = null,
        query: String? = null
    ): Result<PagedItems>

    suspend fun getItemsSummary(): Result<ItemStats>

    suspend fun getMyItems(
        page: Int,
        size: Int,
        type: ItemType? = null,
        status: ItemStatus? = null
    ): Result<MyItemsPage>

    suspend fun getItemById(id: Long): Result<ItemDetail>

    suspend fun updateItem(
        id: Long,
        draft: UpdateItemDraft
    ): Result<ItemDetail>

    suspend fun updateItemStatus(
        id: Long,
        status: ItemStatus
    ): Result<ItemDetail>

    suspend fun deleteItem(id: Long): Result<Unit>

    companion object {
        const val MAX_ITEM_PHOTOS = 4
    }
}
