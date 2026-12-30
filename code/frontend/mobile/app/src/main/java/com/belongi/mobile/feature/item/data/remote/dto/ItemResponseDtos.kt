package com.belongi.mobile.feature.item.data.remote.dto

import com.belongi.mobile.core.network.PagedResponseDto
import com.belongi.mobile.feature.item.domain.model.ItemDetail
import com.belongi.mobile.feature.item.domain.model.ItemImage
import com.belongi.mobile.feature.item.domain.model.ItemReporter
import com.belongi.mobile.feature.item.domain.model.ItemStats
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemSummary
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.domain.model.MyItemsPage
import com.belongi.mobile.feature.item.domain.model.PagedItems
import kotlinx.serialization.Serializable

@Serializable
data class ItemImageResponseDto(
    val id: Long,
    val imageUrl: String,
    val displayOrder: Int = 0,
    val createdAt: String? = null
) {
    fun toDomain(): ItemImage = ItemImage(
        id = id,
        imageUrl = imageUrl,
        displayOrder = displayOrder,
        createdAt = createdAt
    )
}

@Serializable
data class ItemReporterResponseDto(
    val id: Long,
    val fullName: String = "",
    val profileImageUrl: String? = null
) {
    fun toDomain(): ItemReporter = ItemReporter(
        id = id,
        fullName = fullName,
        profileImageUrl = profileImageUrl
    )
}

@Serializable
data class ItemSummaryResponseDto(
    val id: Long,
    val title: String,
    val itemType: String,
    val status: String,
    val categoryId: Long,
    val categoryName: String,
    val locationName: String,
    val city: String,
    val eventDate: String,
    val thumbnailUrl: String? = null,
    val imageCount: Int = 0,
    val createdAt: String? = null
) {
    fun toDomain(): ItemSummary = ItemSummary(
        id = id,
        title = title,
        itemType = ItemType.fromWire(itemType),
        status = ItemStatus.fromWire(status),
        categoryId = categoryId,
        categoryName = categoryName,
        locationName = locationName,
        city = city,
        eventDate = eventDate,
        thumbnailUrl = thumbnailUrl,
        imageCount = imageCount,
        createdAt = createdAt
    )
}

@Serializable
data class ItemDetailResponseDto(
    val id: Long,
    val title: String,
    val description: String,
    val itemType: String,
    val status: String,
    val categoryId: Long,
    val categoryName: String,
    val parentCategoryId: Long? = null,
    val parentCategoryName: String? = null,
    val locationName: String,
    val city: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val eventDate: String,
    val contactPhone: String? = null,
    val images: List<ItemImageResponseDto> = emptyList(),
    val reporter: ItemReporterResponseDto,
    val isOwner: Boolean? = null,
    val owner: Boolean? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
) {
    fun toDomain(): ItemDetail = ItemDetail(
        id = id,
        title = title,
        description = description,
        itemType = ItemType.fromWire(itemType),
        status = ItemStatus.fromWire(status),
        categoryId = categoryId,
        categoryName = categoryName,
        parentCategoryId = parentCategoryId,
        parentCategoryName = parentCategoryName,
        locationName = locationName,
        city = city,
        latitude = latitude,
        longitude = longitude,
        eventDate = eventDate,
        contactPhone = contactPhone,
        images = images.sortedBy { it.displayOrder }.map { it.toDomain() },
        reporter = reporter.toDomain(),
        isOwner = isOwner ?: owner ?: false,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Serializable
data class ItemStatsResponseDto(
    val openFoundCount: Long = 0L,
    val openLostCount: Long = 0L,
    val resolvedCount: Long = 0L
) {
    fun toDomain(): ItemStats = ItemStats(
        openFoundCount = openFoundCount,
        openLostCount = openLostCount,
        resolvedCount = resolvedCount
    )
}

@Serializable
data class MyItemsPageResponseDto(
    val page: PagedResponseDto<ItemSummaryResponseDto>,
    val totalCount: Long = 0L,
    val openCount: Long = 0L,
    val resolvedCount: Long = 0L,
    val closedCount: Long = 0L
) {
    fun toDomain(): MyItemsPage = MyItemsPage(
        pagedItems = page.toDomainPage(),
        totalCount = totalCount,
        openCount = openCount,
        resolvedCount = resolvedCount,
        closedCount = closedCount
    )
}

fun PagedResponseDto<ItemSummaryResponseDto>.toDomainPage(): PagedItems = PagedItems(
    items = content.map { it.toDomain() },
    page = page,
    size = size,
    totalElements = totalElements,
    totalPages = totalPages,
    hasNext = hasNext
)
