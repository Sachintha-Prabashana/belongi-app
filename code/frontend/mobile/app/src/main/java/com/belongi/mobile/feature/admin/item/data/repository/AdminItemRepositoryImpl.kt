package com.belongi.mobile.feature.admin.item.data.repository

import com.belongi.mobile.feature.admin.item.data.remote.ItemAdminApiService
import com.belongi.mobile.feature.admin.item.data.remote.dto.ModerateItemStatusRequestDto
import com.belongi.mobile.feature.admin.item.domain.repository.AdminItemRepository
import com.belongi.mobile.feature.item.data.remote.dto.toDomainPage
import com.belongi.mobile.feature.item.domain.model.ItemDetail
import com.belongi.mobile.feature.item.domain.model.ItemDomainException
import com.belongi.mobile.feature.item.domain.model.ItemFailure
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.domain.model.PagedItems
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class AdminItemRepositoryImpl @Inject constructor(
    private val apiService: ItemAdminApiService,
    @Named("is_api_configured") private val isApiConfigured: Boolean
) : AdminItemRepository {

    override suspend fun getAdminItemsPage(
        page: Int,
        size: Int,
        type: ItemType?,
        status: ItemStatus?,
        query: String?
    ): Result<PagedItems> = executeCall {
        val response = apiService.getAdminItemsPage(
            page = page,
            size = size,
            type = type?.name,
            status = status?.name,
            query = query?.trim()?.takeIf { it.isNotEmpty() }
        )
        val data = response.data
        if (!response.success || data == null) {
            throw ItemDomainException(ItemFailure.SERVER)
        }
        data.toDomainPage()
    }

    override suspend fun moderateItemStatus(
        id: Long,
        status: ItemStatus
    ): Result<ItemDetail> = executeCall {
        val response = apiService.moderateItemStatus(
            id = id,
            request = ModerateItemStatusRequestDto(status = status.name)
        )
        val data = response.data
        if (!response.success || data == null) {
            throw ItemDomainException(ItemFailure.SERVER)
        }
        data.toDomain()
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
        } catch (http: HttpException) {
            val failure = when (http.code()) {
                401 -> ItemFailure.UNAUTHORIZED
                403 -> ItemFailure.FORBIDDEN
                404 -> ItemFailure.NOT_FOUND
                400 -> ItemFailure.INVALID_INPUT
                else -> ItemFailure.SERVER
            }
            Result.failure(ItemDomainException(failure))
        } catch (_: SerializationException) {
            Result.failure(ItemDomainException(ItemFailure.SERVER))
        } catch (_: IOException) {
            Result.failure(ItemDomainException(ItemFailure.NETWORK))
        } catch (_: Exception) {
            Result.failure(ItemDomainException(ItemFailure.SERVER))
        }
    }
}
