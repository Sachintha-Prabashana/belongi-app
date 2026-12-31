package com.belongi.mobile.feature.item.data.repository

import com.belongi.mobile.core.media.LocalImagePreparer
import com.belongi.mobile.core.media.MediaPrepException
import com.belongi.mobile.core.media.MediaPrepFailure
import com.belongi.mobile.core.network.ErrorResponseDto
import com.belongi.mobile.feature.item.data.remote.ItemApiService
import com.belongi.mobile.feature.item.data.remote.dto.CreateItemRequestDto
import com.belongi.mobile.feature.item.data.remote.dto.UpdateItemRequestDto
import com.belongi.mobile.feature.item.data.remote.dto.UpdateItemStatusRequestDto
import com.belongi.mobile.feature.item.data.remote.dto.toDomainPage
import com.belongi.mobile.feature.item.domain.model.CreateItemDraft
import com.belongi.mobile.feature.item.domain.model.ItemDetail
import com.belongi.mobile.feature.item.domain.model.ItemDomainException
import com.belongi.mobile.feature.item.domain.model.ItemFailure
import com.belongi.mobile.feature.item.domain.model.ItemImage
import com.belongi.mobile.feature.item.domain.model.ItemStats
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.domain.model.MyItemsPage
import com.belongi.mobile.feature.item.domain.model.PagedItems
import com.belongi.mobile.feature.item.domain.model.UpdateItemDraft
import com.belongi.mobile.feature.item.domain.repository.ItemRepository
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class ItemRepositoryImpl @Inject constructor(
    private val apiService: ItemApiService,
    private val imagePreparer: LocalImagePreparer,
    private val json: Json,
    @Named("is_api_configured") private val isApiConfigured: Boolean
) : ItemRepository {

    override suspend fun validateLocalImages(
        localUriStrings: List<String>,
        maxAllowedCount: Int
    ): Result<Unit> = try {
        imagePreparer.validateUris(localUriStrings, maxAllowedCount)
        Result.success(Unit)
    } catch (e: MediaPrepException) {
        Result.failure(ItemDomainException(e.failure.toItemFailure()))
    }

    override suspend fun createItem(draft: CreateItemDraft): Result<ItemDetail> = executeCall {
        val response = apiService.createItem(
            CreateItemRequestDto(
                categoryId = draft.categoryId,
                title = draft.title.trim(),
                description = draft.description.trim(),
                itemType = draft.itemType.name,
                locationName = draft.locationName.trim(),
                city = draft.city.trim(),
                latitude = draft.latitude,
                longitude = draft.longitude,
                eventDate = draft.eventDate.toString(),
                contactPhone = draft.contactPhone?.trim()?.takeIf { it.isNotEmpty() }
            )
        )
        val data = response.data
        if (!response.success || data == null) {
            throw ItemDomainException(ItemFailure.SERVER)
        }
        data.toDomain()
    }

    override suspend fun uploadItemImages(
        itemId: Long,
        localUriStrings: List<String>
    ): Result<List<ItemImage>> = executeCall {
        val parts = imagePreparer.prepareMultipartParts(
            localUriStrings = localUriStrings,
            maxAllowedCount = ItemRepository.MAX_ITEM_PHOTOS
        )
        val response = apiService.uploadItemImages(id = itemId, files = parts)
        val data = response.data
        if (!response.success || data == null) {
            throw ItemDomainException(ItemFailure.SERVER)
        }
        data.map { it.toDomain() }
    }

    override suspend fun deleteItemImage(
        itemId: Long,
        imageId: Long
    ): Result<Unit> = executeCall {
        val response = apiService.deleteItemImage(id = itemId, imageId = imageId)
        if (!response.success) {
            throw ItemDomainException(ItemFailure.SERVER)
        }
    }

    override suspend fun getItemsFeed(
        page: Int,
        size: Int,
        type: ItemType?,
        categoryId: Long?,
        city: String?,
        query: String?
    ): Result<PagedItems> = executeCall {
        val response = apiService.getItemsFeed(
            page = page,
            size = size,
            type = type?.name,
            categoryId = categoryId,
            city = city?.trim()?.takeIf { it.isNotEmpty() },
            query = query?.trim()?.takeIf { it.isNotEmpty() }
        )
        val data = response.data
        if (!response.success || data == null) {
            throw ItemDomainException(ItemFailure.SERVER)
        }
        data.toDomainPage()
    }

    override suspend fun getItemsSummary(): Result<ItemStats> = executeCall {
        val response = apiService.getItemsSummary()
        val data = response.data
        if (!response.success || data == null) {
            throw ItemDomainException(ItemFailure.SERVER)
        }
        data.toDomain()
    }

    override suspend fun getMyItems(
        page: Int,
        size: Int,
        type: ItemType?,
        status: ItemStatus?
    ): Result<MyItemsPage> = executeCall {
        val response = apiService.getMyItems(
            page = page,
            size = size,
            type = type?.name,
            status = status?.name
        )
        val data = response.data
        if (!response.success || data == null) {
            throw ItemDomainException(ItemFailure.SERVER)
        }
        data.toDomain()
    }

    override suspend fun getItemById(id: Long): Result<ItemDetail> = executeCall {
        val response = apiService.getItemById(id)
        val data = response.data
        if (!response.success || data == null) {
            throw ItemDomainException(ItemFailure.SERVER)
        }
        data.toDomain()
    }

    override suspend fun updateItem(
        id: Long,
        draft: UpdateItemDraft
    ): Result<ItemDetail> = executeCall {
        val response = apiService.updateItem(
            id = id,
            request = UpdateItemRequestDto(
                categoryId = draft.categoryId,
                title = draft.title.trim(),
                description = draft.description.trim(),
                locationName = draft.locationName.trim(),
                city = draft.city.trim(),
                latitude = draft.latitude,
                longitude = draft.longitude,
                eventDate = draft.eventDate.toString(),
                contactPhone = draft.contactPhone?.trim()?.takeIf { it.isNotEmpty() }
            )
        )
        val data = response.data
        if (!response.success || data == null) {
            throw ItemDomainException(ItemFailure.SERVER)
        }
        data.toDomain()
    }

    override suspend fun updateItemStatus(
        id: Long,
        status: ItemStatus
    ): Result<ItemDetail> = executeCall {
        val response = apiService.updateItemStatus(
            id = id,
            request = UpdateItemStatusRequestDto(status = status.name)
        )
        val data = response.data
        if (!response.success || data == null) {
            throw ItemDomainException(ItemFailure.SERVER)
        }
        data.toDomain()
    }

    override suspend fun deleteItem(id: Long): Result<Unit> = executeCall {
        val response = apiService.deleteItem(id)
        if (!response.success) {
            throw ItemDomainException(ItemFailure.SERVER)
        }
    }

    private suspend fun <T> executeCall(block: suspend () -> T): Result<T> {
        if (!isApiConfigured) {
            return Result.failure(ItemDomainException(ItemFailure.CONFIGURATION))
        }

        return try {
            Result.success(block())
        } catch (ce: CancellationException) {
            throw ce
        } catch (domain: ItemDomainException) {
            Result.failure(domain)
        } catch (media: MediaPrepException) {
            Result.failure(ItemDomainException(media.failure.toItemFailure()))
        } catch (http: HttpException) {
            Result.failure(ItemDomainException(mapHttpException(http)))
        } catch (_: SerializationException) {
            Result.failure(ItemDomainException(ItemFailure.SERVER))
        } catch (_: IOException) {
            Result.failure(ItemDomainException(ItemFailure.NETWORK))
        } catch (_: Exception) {
            Result.failure(ItemDomainException(ItemFailure.SERVER))
        }
    }

    private fun mapHttpException(exception: HttpException): ItemFailure {
        val message = runCatching { exception.response()?.errorBody()?.string() }
            .getOrNull()
            ?.let {
                runCatching { json.decodeFromString(ErrorResponseDto.serializer(), it) }
                    .getOrNull()?.data?.message
            }
            .orEmpty()

        return when (exception.code()) {
            401 -> ItemFailure.UNAUTHORIZED
            403 -> ItemFailure.FORBIDDEN
            404 -> ItemFailure.NOT_FOUND
            413 -> ItemFailure.PHOTO_TOO_LARGE
            502 -> ItemFailure.MEDIA_STORAGE
            400 -> when {
                message.contains("inactive", ignoreCase = true) ->
                    ItemFailure.INACTIVE_CATEGORY
                message.contains("more image", ignoreCase = true) ||
                    message.contains("Maximum of", ignoreCase = true) ->
                    ItemFailure.PHOTO_MAX_COUNT_EXCEEDED
                message.contains("JPEG", ignoreCase = true) ||
                    message.contains("WebP", ignoreCase = true) ||
                    message.contains("format", ignoreCase = true) ->
                    ItemFailure.PHOTO_INVALID_FORMAT
                message.contains("5 MB", ignoreCase = true) ||
                    message.contains("size", ignoreCase = true) ->
                    ItemFailure.PHOTO_TOO_LARGE
                else -> ItemFailure.INVALID_INPUT
            }
            else -> ItemFailure.SERVER
        }
    }

    private fun MediaPrepFailure.toItemFailure(): ItemFailure = when (this) {
        MediaPrepFailure.MAX_COUNT_EXCEEDED -> ItemFailure.PHOTO_MAX_COUNT_EXCEEDED
        MediaPrepFailure.INVALID_FORMAT -> ItemFailure.PHOTO_INVALID_FORMAT
        MediaPrepFailure.TOO_LARGE -> ItemFailure.PHOTO_TOO_LARGE
        MediaPrepFailure.READ_FAILED -> ItemFailure.PHOTO_READ_FAILED
    }
}
