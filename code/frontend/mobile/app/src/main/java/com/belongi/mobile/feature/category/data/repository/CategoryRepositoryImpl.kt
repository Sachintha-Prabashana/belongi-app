package com.belongi.mobile.feature.category.data.repository

import com.belongi.mobile.feature.category.data.remote.CategoryApiService
import com.belongi.mobile.feature.category.domain.model.CategoryNode
import com.belongi.mobile.feature.category.domain.repository.CategoryRepository
import com.belongi.mobile.feature.item.domain.model.ItemDomainException
import com.belongi.mobile.feature.item.domain.model.ItemFailure
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val apiService: CategoryApiService,
    @Named("is_api_configured") private val isApiConfigured: Boolean
) : CategoryRepository {

    private val cacheMutex = Mutex()
    private var cachedTree: List<CategoryNode>? = null

    override suspend fun getActiveCategoryTree(forceRefresh: Boolean): Result<List<CategoryNode>> {
        if (!isApiConfigured) {
            return Result.failure(ItemDomainException(ItemFailure.CONFIGURATION))
        }

        return cacheMutex.withLock {
            if (!forceRefresh && cachedTree != null) {
                return@withLock Result.success(cachedTree.orEmpty())
            }

            try {
                val response = apiService.getActiveCategoryTree()
                val data = response.data
                if (!response.success || data == null) {
                    return@withLock Result.failure(ItemDomainException(ItemFailure.SERVER))
                }
                val tree = data.map { it.toDomain() }
                cachedTree = tree
                Result.success(tree)
            } catch (ce: CancellationException) {
                throw ce
            } catch (http: HttpException) {
                val failure = when (http.code()) {
                    401 -> ItemFailure.UNAUTHORIZED
                    403 -> ItemFailure.FORBIDDEN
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
}
