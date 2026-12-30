package com.belongi.mobile.feature.item.domain.model

import com.belongi.mobile.feature.category.domain.model.CategoryNode
import java.time.LocalDate

enum class ItemType {
    LOST,
    FOUND;

    companion object {
        fun fromWire(value: String?): ItemType =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: LOST
    }
}

enum class ItemStatus {
    OPEN,
    CLOSED,
    RESOLVED,
    REMOVED;

    companion object {
        fun fromWire(value: String?): ItemStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: OPEN
    }
}

data class ItemImage(
    val id: Long,
    val imageUrl: String,
    val displayOrder: Int,
    val createdAt: String? = null
)

data class ItemReporter(
    val id: Long,
    val fullName: String,
    val profileImageUrl: String? = null
) {
    val initials: String
        get() = fullName
            .trim()
            .split("\\s+".toRegex())
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "U" }
}

data class ItemSummary(
    val id: Long,
    val title: String,
    val itemType: ItemType,
    val status: ItemStatus,
    val categoryId: Long,
    val categoryName: String,
    val locationName: String,
    val city: String,
    val eventDate: String,
    val thumbnailUrl: String? = null,
    val imageCount: Int = 0,
    val createdAt: String? = null
)

data class ItemDetail(
    val id: Long,
    val title: String,
    val description: String,
    val itemType: ItemType,
    val status: ItemStatus,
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
    val images: List<ItemImage> = emptyList(),
    val reporter: ItemReporter,
    val isOwner: Boolean = false,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class ItemStats(
    val openFoundCount: Long = 0L,
    val openLostCount: Long = 0L,
    val resolvedCount: Long = 0L
)

data class PagedItems(
    val items: List<ItemSummary>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
    val hasNext: Boolean
)

data class MyItemsPage(
    val pagedItems: PagedItems,
    val totalCount: Long,
    val openCount: Long,
    val resolvedCount: Long,
    val closedCount: Long
)

data class HomeFeedSnapshot(
    val stats: ItemStats,
    val categories: List<CategoryNode>,
    val recentFound: List<ItemSummary>,
    val recentLost: List<ItemSummary>,
    val latestMyReport: ItemSummary?,
    val myTotalReportsCount: Long
)

data class CreateItemDraft(
    val categoryId: Long,
    val title: String,
    val description: String,
    val itemType: ItemType,
    val locationName: String,
    val city: String,
    val eventDate: LocalDate,
    val contactPhone: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

data class UpdateItemDraft(
    val categoryId: Long,
    val title: String,
    val description: String,
    val locationName: String,
    val city: String,
    val eventDate: LocalDate,
    val contactPhone: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)
