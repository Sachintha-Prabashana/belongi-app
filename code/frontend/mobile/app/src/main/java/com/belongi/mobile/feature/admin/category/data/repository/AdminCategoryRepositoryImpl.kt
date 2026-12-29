package com.belongi.mobile.feature.admin.category.data.repository

import com.belongi.mobile.core.network.ErrorResponseDto
import com.belongi.mobile.feature.admin.category.data.remote.CategoryAdminApiService
import com.belongi.mobile.feature.admin.category.data.remote.dto.CreateCategoryRequestDto
import com.belongi.mobile.feature.admin.category.data.remote.dto.UpdateCategoryRequestDto
import com.belongi.mobile.feature.admin.category.data.remote.dto.UpdateCategoryStatusRequestDto
import com.belongi.mobile.feature.admin.category.domain.model.AdminCategory
import com.belongi.mobile.feature.admin.category.domain.model.AdminCategoryPage
import com.belongi.mobile.feature.admin.category.domain.model.CategoryFailure
import com.belongi.mobile.feature.admin.category.domain.repository.AdminCategoryRepository
import com.belongi.mobile.feature.admin.category.domain.repository.CategoryDomainException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class AdminCategoryRepositoryImpl @Inject constructor(
    private val apiService: CategoryAdminApiService,
    private val json: Json,
    @Named("is_api_configured") private val isApiConfigured: Boolean
) : AdminCategoryRepository {

    override suspend fun getAdminCategoriesPage(
        page: Int,
        size: Int,
        active: Boolean?,
        rootOnly: Boolean,
        query: String?
    ): Result<AdminCategoryPage> = executeCall(isDelete = false) {
        val response = apiService.getAdminCategoriesPage(
            page = page,
            size = size,
            active = active,
            rootOnly = rootOnly,
            query = query?.trim()?.takeIf { it.isNotEmpty() }
        )
        val data = response.data
        if (!response.success || data == null) {
            throw CategoryDomainException(CategoryFailure.SERVER)
        }
        data.toDomain()
    }

    override suspend fun getActiveCategories(): Result<List<AdminCategory>> =
        executeCall(isDelete = false) {
            val response = apiService.getActiveCategories()
            val data = response.data
            if (!response.success || data == null) {
                throw CategoryDomainException(CategoryFailure.SERVER)
            }
            data.map { it.toDomain() }
        }

    override suspend fun createCategory(
        name: String,
        description: String?,
        parentId: Long?
    ): Result<AdminCategory> = executeCall(isDelete = false) {
        val response = apiService.createCategory(
            CreateCategoryRequestDto(
                name = name,
                description = description,
                parentId = parentId
            )
        )
        val data = response.data
        if (!response.success || data == null) {
            throw CategoryDomainException(CategoryFailure.SERVER)
        }
        data.toDomain()
    }

    override suspend fun updateCategory(
        id: Long,
        name: String,
        description: String?,
        parentId: Long?,
        isActive: Boolean
    ): Result<AdminCategory> = executeCall(isDelete = false) {
        val response = apiService.updateCategory(
            id = id,
            request = UpdateCategoryRequestDto(
                name = name,
                description = description,
                parentId = parentId,
                isActive = isActive
            )
        )
        val data = response.data
        if (!response.success || data == null) {
            throw CategoryDomainException(CategoryFailure.SERVER)
        }
        data.toDomain()
    }

    override suspend fun updateCategoryStatus(
        id: Long,
        isActive: Boolean
    ): Result<AdminCategory> = executeCall(isDelete = false) {
        val response = apiService.updateCategoryStatus(
            id = id,
            request = UpdateCategoryStatusRequestDto(isActive = isActive)
        )
        val data = response.data
        if (!response.success || data == null) {
            throw CategoryDomainException(CategoryFailure.SERVER)
        }
        data.toDomain()
    }

    override suspend fun deleteCategory(id: Long): Result<Unit> = executeCall(isDelete = true) {
        val response = apiService.deleteCategory(id)
        if (!response.success) {
            throw CategoryDomainException(CategoryFailure.SERVER)
        }
    }

    private suspend fun <T> executeCall(
        isDelete: Boolean,
        block: suspend () -> T
    ): Result<T> {
        if (!isApiConfigured) {
            return Result.failure(CategoryDomainException(CategoryFailure.CONFIGURATION))
        }

        return try {
            Result.success(block())
        } catch (ce: CancellationException) {
            throw ce
        } catch (domain: CategoryDomainException) {
            Result.failure(domain)
        } catch (http: HttpException) {
            Result.failure(CategoryDomainException(mapHttpException(http, isDelete)))
        } catch (_: SerializationException) {
            Result.failure(CategoryDomainException(CategoryFailure.SERVER))
        } catch (_: IOException) {
            Result.failure(CategoryDomainException(CategoryFailure.NETWORK))
        } catch (_: Exception) {
            Result.failure(CategoryDomainException(CategoryFailure.SERVER))
        }
    }

    private fun mapHttpException(exception: HttpException, isDelete: Boolean): CategoryFailure {
        val message = runCatching { exception.response()?.errorBody()?.string() }
            .getOrNull()
            ?.let {
                runCatching { json.decodeFromString(ErrorResponseDto.serializer(), it) }
                    .getOrNull()?.data?.message
            }
            .orEmpty()

        return when (exception.code()) {
            401 -> CategoryFailure.UNAUTHORIZED
            403 -> CategoryFailure.FORBIDDEN
            404 -> CategoryFailure.NOT_FOUND
            409 -> if (isDelete) CategoryFailure.DELETE_BLOCKED else CategoryFailure.DUPLICATE_NAME
            400 -> when {
                message.contains("active subcategories", ignoreCase = true) ->
                    CategoryFailure.HAS_ACTIVE_CHILDREN
                message.contains("inactive parent", ignoreCase = true) ||
                    message.contains("parent category is inactive", ignoreCase = true) ->
                    CategoryFailure.INACTIVE_PARENT
                message.contains("own parent", ignoreCase = true) ||
                    message.contains("circular", ignoreCase = true) ->
                    CategoryFailure.CIRCULAR_HIERARCHY
                else -> CategoryFailure.INVALID_INPUT
            }
            else -> CategoryFailure.SERVER
        }
    }
}
