package com.belongi.mobile.feature.item.domain.usecase

import com.belongi.mobile.feature.item.domain.model.CreateItemDraft
import com.belongi.mobile.feature.item.domain.model.ItemDetail
import com.belongi.mobile.feature.item.domain.model.ItemDomainException
import com.belongi.mobile.feature.item.domain.model.ItemFailure
import com.belongi.mobile.feature.item.domain.model.UpdateItemDraft
import com.belongi.mobile.feature.item.domain.repository.ItemRepository
import javax.inject.Inject

sealed interface SubmitItemReportOutcome {
    data class Success(val item: ItemDetail) : SubmitItemReportOutcome
    data class PartialPhotoFailure(
        val createdItem: ItemDetail,
        val failure: ItemFailure
    ) : SubmitItemReportOutcome
    data class Failure(val failure: ItemFailure) : SubmitItemReportOutcome
}

/**
 * Coordinates the single-screen Report Lost / Found form across two backend endpoints:
 *   1. Pre-validates local image URIs (<= 4 files, JPEG/PNG/WebP, <= 5 MB) BEFORE creating the item.
 *   2. Calls POST /api/v1/items (or PUT /api/v1/items/{id} if retrying after a partial photo failure)
 *      so retrying NEVER creates duplicate items in PostgreSQL.
 *   3. Calls POST /api/v1/items/{id}/images when 1..4 photos are attached.
 */
class SubmitItemReportUseCase @Inject constructor(
    private val repository: ItemRepository
) {
    suspend operator fun invoke(
        draft: CreateItemDraft,
        localPhotoUris: List<String>,
        existingCreatedItem: ItemDetail? = null,
        onStageChanged: (SubmitStage) -> Unit = {}
    ): SubmitItemReportOutcome {
        if (localPhotoUris.isNotEmpty()) {
            val preCheck = repository.validateLocalImages(
                localUriStrings = localPhotoUris,
                maxAllowedCount = ItemRepository.MAX_ITEM_PHOTOS
            )
            if (preCheck.isFailure) {
                return SubmitItemReportOutcome.Failure(preCheck.exceptionOrNull().toItemFailure())
            }
        }

        val savedItem: ItemDetail = if (existingCreatedItem == null) {
            onStageChanged(SubmitStage.SAVING_DETAILS)
            val createResult = repository.createItem(draft)
            createResult.getOrElse { err ->
                return SubmitItemReportOutcome.Failure(err.toItemFailure())
            }
        } else {
            onStageChanged(SubmitStage.SAVING_DETAILS)
            val updateResult = repository.updateItem(
                id = existingCreatedItem.id,
                draft = UpdateItemDraft(
                    categoryId = draft.categoryId,
                    title = draft.title,
                    description = draft.description,
                    locationName = draft.locationName,
                    city = draft.city,
                    eventDate = draft.eventDate,
                    contactPhone = draft.contactPhone,
                    latitude = draft.latitude,
                    longitude = draft.longitude
                )
            )
            updateResult.getOrDefault(existingCreatedItem)
        }

        if (localPhotoUris.isEmpty()) {
            return SubmitItemReportOutcome.Success(savedItem)
        }

        onStageChanged(SubmitStage.UPLOADING_PHOTOS)
        val uploadResult = repository.uploadItemImages(
            itemId = savedItem.id,
            localUriStrings = localPhotoUris
        )

        return uploadResult.fold(
            onSuccess = { uploadedImages ->
                SubmitItemReportOutcome.Success(
                    savedItem.copy(images = uploadedImages)
                )
            },
            onFailure = { err ->
                SubmitItemReportOutcome.PartialPhotoFailure(
                    createdItem = savedItem,
                    failure = err.toItemFailure()
                )
            }
        )
    }
}

enum class SubmitStage {
    SAVING_DETAILS,
    UPLOADING_PHOTOS
}

internal fun Throwable?.toItemFailure(): ItemFailure =
    (this as? ItemDomainException)?.failure ?: ItemFailure.SERVER
