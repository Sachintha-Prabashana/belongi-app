package com.belongi.mobile.feature.item.domain.usecase

import com.belongi.mobile.feature.item.domain.model.ItemDetail
import com.belongi.mobile.feature.item.domain.model.ItemDomainException
import com.belongi.mobile.feature.item.domain.model.ItemFailure
import com.belongi.mobile.feature.item.domain.model.UpdateItemDraft
import com.belongi.mobile.feature.item.domain.repository.ItemRepository
import javax.inject.Inject

class UpdateItemReportUseCase @Inject constructor(
    private val repository: ItemRepository
) {
    suspend operator fun invoke(
        itemId: Long,
        draft: UpdateItemDraft,
        keptRemoteImageCount: Int,
        removedRemoteImageIds: List<Long>,
        newLocalPhotoUris: List<String>
    ): Result<ItemDetail> {
        val totalAfterEdit = keptRemoteImageCount + newLocalPhotoUris.size
        if (totalAfterEdit > ItemRepository.MAX_ITEM_PHOTOS) {
            return Result.failure(ItemDomainException(ItemFailure.PHOTO_MAX_COUNT_EXCEEDED))
        }

        if (newLocalPhotoUris.isNotEmpty()) {
            val remainingSlots = ItemRepository.MAX_ITEM_PHOTOS - keptRemoteImageCount
            val preCheck = repository.validateLocalImages(
                localUriStrings = newLocalPhotoUris,
                maxAllowedCount = remainingSlots
            )
            if (preCheck.isFailure) {
                return Result.failure(
                    preCheck.exceptionOrNull() ?: ItemDomainException(ItemFailure.INVALID_INPUT)
                )
            }
        }

        val updatedItem = repository.updateItem(itemId, draft)
            .getOrElse { return Result.failure(it) }

        for (removedImageId in removedRemoteImageIds) {
            repository.deleteItemImage(itemId = itemId, imageId = removedImageId)
                .getOrElse { return Result.failure(it) }
        }

        if (newLocalPhotoUris.isNotEmpty()) {
            repository.uploadItemImages(itemId = itemId, localUriStrings = newLocalPhotoUris)
                .getOrElse { return Result.failure(it) }
        }

        return if (removedRemoteImageIds.isEmpty() && newLocalPhotoUris.isEmpty()) {
            Result.success(updatedItem)
        } else {
            repository.getItemById(itemId).recover { updatedItem }
        }
    }
}
