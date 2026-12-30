package com.belongi.mobile.feature.item.presentation.report

import androidx.annotation.StringRes
import com.belongi.mobile.feature.category.domain.model.CategoryNode
import com.belongi.mobile.feature.item.domain.model.ItemDetail
import com.belongi.mobile.feature.item.domain.model.ItemImage
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.domain.repository.ItemRepository
import com.belongi.mobile.feature.item.domain.usecase.SubmitStage
import java.time.LocalDate

sealed interface ReportFormMode {
    data class Create(val itemType: ItemType) : ReportFormMode
    data class Edit(val itemId: Long) : ReportFormMode
}

data class ReportItemUiState(
    val isEditMode: Boolean = false,
    val editingItemId: Long? = null,
    val itemType: ItemType = ItemType.LOST,
    val isInitialLoading: Boolean = false,
    val initialLoadErrorRes: Int? = null,

    val existingRemotePhotos: List<ItemImage> = emptyList(),
    val removedRemoteImageIds: List<Long> = emptyList(),
    val newLocalPhotoUris: List<String> = emptyList(),
    @param:StringRes val photoErrorRes: Int? = null,

    val title: String = "",
    @param:StringRes val titleErrorRes: Int? = null,

    val description: String = "",
    @param:StringRes val descriptionErrorRes: Int? = null,

    val selectedCategoryId: Long? = null,
    val selectedCategoryLabel: String = "",
    @param:StringRes val categoryErrorRes: Int? = null,

    val eventDate: LocalDate = LocalDate.now(),
    @param:StringRes val dateErrorRes: Int? = null,
    val isDatePickerOpen: Boolean = false,

    val locationName: String = "",
    @param:StringRes val locationErrorRes: Int? = null,

    val city: String = "",
    @param:StringRes val cityErrorRes: Int? = null,

    val contactPhone: String = "",
    @param:StringRes val phoneErrorRes: Int? = null,

    val categories: List<CategoryNode> = emptyList(),
    val isCategoriesLoading: Boolean = false,
    val isCategoriesError: Boolean = false,
    val isCategorySheetOpen: Boolean = false,

    val isSubmitting: Boolean = false,
    val submitStage: SubmitStage? = null,
    @param:StringRes val bannerErrorRes: Int? = null,

    // Set when Step 1 (POST /items) succeeded but Step 2 (POST /items/{id}/images) failed
    val partialCreatedItem: ItemDetail? = null,

    // Set when create flow completes (renders IP17c Report Submitted confirmation view)
    val submittedItem: ItemDetail? = null
) {
    val totalPhotoCount: Int
        get() = existingRemotePhotos.size + newLocalPhotoUris.size

    val remainingPhotoSlots: Int
        get() = (ItemRepository.MAX_ITEM_PHOTOS - totalPhotoCount).coerceAtLeast(0)
}

sealed interface ReportItemEvent {
    data class EditCompleted(val itemId: Long) : ReportItemEvent
}
