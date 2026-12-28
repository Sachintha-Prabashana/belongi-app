package com.belongi.mobile

import com.belongi.mobile.core.network.ApiResponseDto
import com.belongi.mobile.feature.admin.category.data.remote.CategoryAdminApiService
import com.belongi.mobile.feature.admin.category.data.remote.dto.CategoryResponseDto
import com.belongi.mobile.feature.admin.category.data.remote.dto.CreateCategoryRequestDto
import com.belongi.mobile.feature.admin.category.data.remote.dto.UpdateCategoryRequestDto
import com.belongi.mobile.feature.admin.category.data.remote.dto.UpdateCategoryStatusRequestDto
import com.belongi.mobile.feature.admin.category.data.repository.AdminCategoryRepositoryImpl
import com.belongi.mobile.feature.admin.category.domain.model.AdminCategory
import com.belongi.mobile.feature.admin.category.domain.model.CategoryDescriptionError
import com.belongi.mobile.feature.admin.category.domain.model.CategoryFailure
import com.belongi.mobile.feature.admin.category.domain.model.CategoryFilter
import com.belongi.mobile.feature.admin.category.domain.model.CategoryNameError
import com.belongi.mobile.feature.admin.category.domain.repository.AdminCategoryRepository
import com.belongi.mobile.feature.admin.category.domain.repository.CategoryDomainException
import com.belongi.mobile.feature.admin.category.domain.usecase.CreateCategoryUseCase
import com.belongi.mobile.feature.admin.category.domain.usecase.DeleteCategoryUseCase
import com.belongi.mobile.feature.admin.category.domain.usecase.GetAdminCategoriesUseCase
import com.belongi.mobile.feature.admin.category.domain.usecase.ToggleCategoryStatusUseCase
import com.belongi.mobile.feature.admin.category.domain.usecase.UpdateCategoryUseCase
import com.belongi.mobile.feature.admin.category.domain.usecase.ValidateCategoryInputUseCase
import com.belongi.mobile.feature.admin.category.presentation.AdminCategoriesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class AdminCategoryTest {

    private val testDispatcher = StandardTestDispatcher()
    private val validateUseCase = ValidateCategoryInputUseCase()
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `validateCategoryInput catches blank name, overly long name and description`() {
        assertTrue(validateUseCase("  Electronics  ", "  Gadgets  ").isValid)
        assertEquals(CategoryNameError.REQUIRED, validateUseCase("   ", "").nameError)
        assertEquals(CategoryNameError.TOO_LONG, validateUseCase("a".repeat(101), "").nameError)
        assertEquals(CategoryDescriptionError.TOO_LONG, validateUseCase("Keys", "d".repeat(1001)).descriptionError)
    }

    @Test
    fun `repository maps 409 duplicate, 409 delete blocked, 400 hierarchy, 403, and IOException`() = runTest {
        val duplicateRepo = AdminCategoryRepositoryImpl(
            apiService = fakeApi(createBlock = { throw httpError(409, """{"success":false,"data":{"message":"Category name already exists"}}""") }),
            json = json,
            isApiConfigured = true
        )
        assertFailure(CategoryFailure.DUPLICATE_NAME, duplicateRepo.createCategory("Keys", null, null))

        val deleteBlockedRepo = AdminCategoryRepositoryImpl(
            apiService = fakeApi(deleteBlock = { throw httpError(409, """{"success":false,"data":{"message":"Cannot delete a category that has subcategories"}}""") }),
            json = json,
            isApiConfigured = true
        )
        assertFailure(CategoryFailure.DELETE_BLOCKED, deleteBlockedRepo.deleteCategory(1L))

        val circularRepo = AdminCategoryRepositoryImpl(
            apiService = fakeApi(updateBlock = { _, _ -> throw httpError(400, """{"success":false,"data":{"message":"Circular category hierarchy is not allowed"}}""") }),
            json = json,
            isApiConfigured = true
        )
        assertFailure(CategoryFailure.CIRCULAR_HIERARCHY, circularRepo.updateCategory(1L, "A", null, 2L, true))

        val forbiddenRepo = AdminCategoryRepositoryImpl(
            apiService = fakeApi(listBlock = { throw httpError(403, """{"success":false,"data":{"message":"Forbidden"}}""") }),
            json = json,
            isApiConfigured = true
        )
        assertFailure(CategoryFailure.FORBIDDEN, forbiddenRepo.getAllCategories())

        val offlineRepo = AdminCategoryRepositoryImpl(
            apiService = fakeApi(listBlock = { throw IOException("No network") }),
            json = json,
            isApiConfigured = true
        )
        assertFailure(CategoryFailure.NETWORK, offlineRepo.getAllCategories())
    }

    @Test
    fun `viewModel builds hierarchy, manages single-open swipe reveal, filters parents, and handles 409 delete guard`() = runTest {
        val electronics = AdminCategory(1L, "Electronics", "Devices", parentId = null, isActive = true)
        val audio = AdminCategory(2L, "Audio", parentId = 1L, parentName = "Electronics", isActive = true)
        val earbuds = AdminCategory(3L, "Earbuds", parentId = 2L, parentName = "Audio", isActive = true)
        val seasonal = AdminCategory(4L, "Seasonal Gear", parentId = null, isActive = false)

        val repo = FakeAdminCategoryRepository(listOf(electronics, audio, earbuds, seasonal))
        val vm = buildViewModel(repo)

        advanceUntilIdle()
        assertEquals(4, vm.uiState.value.totalCount)
        assertEquals(3, vm.uiState.value.activeCount)
        assertEquals(1, vm.uiState.value.inactiveCount)
        assertEquals(2, vm.uiState.value.visibleNodes.size)

        // Single-open swipe reveal state
        vm.onCategoryRevealChanged(1L, true)
        assertEquals(1L, vm.uiState.value.revealedCategoryId)
        vm.onCategoryRevealChanged(4L, true)
        assertEquals(4L, vm.uiState.value.revealedCategoryId)
        vm.onCategoryRevealChanged(1L, false)
        assertEquals(4L, vm.uiState.value.revealedCategoryId)

        // Edit sheet excludes self and descendants (1, 2, 3) plus inactive (4)
        vm.onOpenEditSheet(electronics)
        assertNull(vm.uiState.value.revealedCategoryId)
        assertTrue(vm.uiState.value.formSheet!!.availableParents.isEmpty())
        vm.onDismissFormSheet()

        // Search auto-expands parent matching subcategory
        vm.onSearchQueryChanged("Audio")
        assertTrue(1L in vm.uiState.value.expandedRootIds)
        vm.onSearchQueryChanged("")

        // Inactive filter shows only Seasonal Gear
        vm.onFilterSelected(CategoryFilter.INACTIVE)
        assertEquals(1, vm.uiState.value.visibleNodes.size)
        assertEquals("Seasonal Gear", vm.uiState.value.visibleNodes.first().category.name)

        // 409 Delete guard -> switches dialog to Deactivate instead -> succeeds
        repo.nextDeleteFailure = CategoryFailure.DELETE_BLOCKED
        vm.onRequestDelete(electronics)
        vm.onConfirmDelete()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.deleteDialog!!.isBlocked)
        assertFalse(vm.uiState.value.deleteDialog!!.isSubmitting)

        repo.nextDeleteFailure = null
        vm.onDeactivateInstead()
        advanceUntilIdle()
        assertNull(vm.uiState.value.deleteDialog)
        assertEquals(R.string.admin_category_success_deactivated, vm.uiState.value.banner?.messageRes)
    }

    private fun buildViewModel(repo: AdminCategoryRepository) = AdminCategoriesViewModel(
        getAdminCategoriesUseCase = GetAdminCategoriesUseCase(repo),
        validateCategoryInputUseCase = validateUseCase,
        createCategoryUseCase = CreateCategoryUseCase(repo),
        updateCategoryUseCase = UpdateCategoryUseCase(repo),
        toggleCategoryStatusUseCase = ToggleCategoryStatusUseCase(repo),
        deleteCategoryUseCase = DeleteCategoryUseCase(repo)
    )

    private fun <T> assertFailure(expected: CategoryFailure, result: Result<T>) {
        val ex = result.exceptionOrNull() as? CategoryDomainException
        assertNotNull(ex)
        assertEquals(expected, ex?.failure)
    }

    private fun httpError(code: Int, body: String): HttpException =
        HttpException(Response.error<Any>(code, body.toResponseBody("application/json".toMediaType())))

    private fun fakeApi(
        listBlock: suspend (Boolean?) -> ApiResponseDto<List<CategoryResponseDto>> = { ApiResponseDto(true, emptyList()) },
        createBlock: suspend (CreateCategoryRequestDto) -> ApiResponseDto<CategoryResponseDto> = { error("Unused") },
        updateBlock: suspend (Long, UpdateCategoryRequestDto) -> ApiResponseDto<CategoryResponseDto> = { _, _ -> error("Unused") },
        deleteBlock: suspend (Long) -> ApiResponseDto<Map<String, String>> = { error("Unused") }
    ): CategoryAdminApiService = object : CategoryAdminApiService {
        override suspend fun getAllCategories(active: Boolean?) = listBlock(active)
        override suspend fun createCategory(request: CreateCategoryRequestDto) = createBlock(request)
        override suspend fun updateCategory(id: Long, request: UpdateCategoryRequestDto) = updateBlock(id, request)
        override suspend fun updateCategoryStatus(id: Long, request: UpdateCategoryStatusRequestDto) = error("Unused")
        override suspend fun deleteCategory(id: Long) = deleteBlock(id)
    }

    private class FakeAdminCategoryRepository(initial: List<AdminCategory>) : AdminCategoryRepository {
        private val items = initial.toMutableList()
        var nextDeleteFailure: CategoryFailure? = null

        override suspend fun getAllCategories(active: Boolean?): Result<List<AdminCategory>> =
            Result.success(items.toList())

        override suspend fun createCategory(name: String, description: String?, parentId: Long?): Result<AdminCategory> {
            val created = AdminCategory(id = (items.maxOfOrNull { it.id } ?: 0L) + 1L, name = name, description = description, parentId = parentId)
            items.add(created)
            return Result.success(created)
        }

        override suspend fun updateCategory(
            id: Long,
            name: String,
            description: String?,
            parentId: Long?,
            isActive: Boolean
        ): Result<AdminCategory> {
            val idx = items.indexOfFirst { it.id == id }
            val updated = items[idx].copy(name = name, description = description, parentId = parentId, isActive = isActive)
            items[idx] = updated
            return Result.success(updated)
        }

        override suspend fun updateCategoryStatus(id: Long, isActive: Boolean): Result<AdminCategory> {
            val idx = items.indexOfFirst { it.id == id }
            val updated = items[idx].copy(isActive = isActive)
            items[idx] = updated
            return Result.success(updated)
        }

        override suspend fun deleteCategory(id: Long): Result<Unit> {
            nextDeleteFailure?.let { return Result.failure(CategoryDomainException(it)) }
            items.removeAll { it.id == id }
            return Result.success(Unit)
        }
    }
}
