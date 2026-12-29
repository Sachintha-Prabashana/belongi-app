package com.belongi.mobile.feature.admin.category.presentation

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.belongi.mobile.R
import com.belongi.mobile.feature.admin.category.domain.model.AdminCategory
import com.belongi.mobile.feature.admin.category.domain.model.AdminCategoryNode
import com.belongi.mobile.feature.admin.category.domain.model.CategoryDescriptionError
import com.belongi.mobile.feature.admin.category.domain.model.CategoryFailure
import com.belongi.mobile.feature.admin.category.domain.model.CategoryFilter
import com.belongi.mobile.feature.admin.category.domain.model.CategoryNameError
import com.belongi.mobile.feature.admin.category.domain.repository.CategoryDomainException
import com.belongi.mobile.feature.admin.category.domain.usecase.CreateCategoryUseCase
import com.belongi.mobile.feature.admin.category.domain.usecase.DeleteCategoryUseCase
import com.belongi.mobile.feature.admin.category.domain.usecase.GetAdminCategoriesUseCase
import com.belongi.mobile.feature.admin.category.domain.usecase.GetEligibleParentCategoriesUseCase
import com.belongi.mobile.feature.admin.category.domain.usecase.ToggleCategoryStatusUseCase
import com.belongi.mobile.feature.admin.category.domain.usecase.UpdateCategoryUseCase
import com.belongi.mobile.feature.admin.category.domain.usecase.ValidateCategoryInputUseCase
import com.belongi.mobile.ui.components.AppBannerVariant
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminCategoriesViewModel @Inject constructor(
    private val getAdminCategoriesUseCase: GetAdminCategoriesUseCase,
    private val getEligibleParentCategoriesUseCase: GetEligibleParentCategoriesUseCase,
    private val validateCategoryInputUseCase: ValidateCategoryInputUseCase,
    private val createCategoryUseCase: CreateCategoryUseCase,
    private val updateCategoryUseCase: UpdateCategoryUseCase,
    private val toggleCategoryStatusUseCase: ToggleCategoryStatusUseCase,
    private val deleteCategoryUseCase: DeleteCategoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminCategoriesUiState())
    val uiState: StateFlow<AdminCategoriesUiState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null
    private var searchDebounceJob: Job? = null
    private var cachedActiveCategories: List<AdminCategory> = emptyList()

    init {
        loadCategories(isRefresh = false)
    }

    fun loadCategories(isRefresh: Boolean = true, scrollToTop: Boolean = false) {
        fetchJob?.cancel()
        searchDebounceJob?.cancel()

        fetchJob = viewModelScope.launch {
            val snapshot = _uiState.value
            val (activeParam, rootOnlyParam) = snapshot.selectedFilter.toQueryParams()
            val queryParam = snapshot.searchQuery.trim().takeIf { it.isNotEmpty() }

            _uiState.update { state ->
                state.copy(
                    isLoading = !isRefresh && state.visibleNodes.isEmpty(),
                    isRefreshing = isRefresh,
                    isLoadingMore = false,
                    loadErrorRes = if (state.visibleNodes.isEmpty()) null else state.loadErrorRes,
                    loadMoreErrorRes = null,
                    revealedCategoryId = null
                )
            }

            getAdminCategoriesUseCase(
                page = 0,
                size = PAGE_SIZE,
                active = activeParam,
                rootOnly = rootOnlyParam,
                query = queryParam
            ).fold(
                onSuccess = { pageData ->
                    val autoExpanded = if (queryParam != null) {
                        pageData.nodes
                            .filter { it.subcategories.isNotEmpty() }
                            .map { it.category.id }
                            .toSet() + _uiState.value.expandedRootIds
                    } else {
                        _uiState.value.expandedRootIds
                    }

                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            isLoadingMore = false,
                            visibleNodes = pageData.nodes,
                            currentPage = pageData.page,
                            hasNextPage = pageData.hasNext,
                            expandedRootIds = autoExpanded,
                            totalCount = pageData.totalCategoriesCount,
                            activeCount = pageData.activeCategoriesCount,
                            inactiveCount = pageData.inactiveCategoriesCount,
                            loadErrorRes = null,
                            loadMoreErrorRes = null,
                            scrollToTopSignal = if (scrollToTop) state.scrollToTopSignal + 1 else state.scrollToTopSignal
                        )
                    }
                },
                onFailure = { error ->
                    val failure = error.toCategoryFailure()
                    val messageRes = failure.toStringRes()
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            isLoadingMore = false,
                            loadErrorRes = if (state.visibleNodes.isEmpty()) messageRes else null,
                            banner = if (state.visibleNodes.isNotEmpty()) {
                                CategoryBannerMessage(messageRes, AppBannerVariant.ERROR)
                            } else {
                                state.banner
                            }
                        )
                    }
                }
            )
        }
    }

    fun loadNextPage() {
        val snapshot = _uiState.value
        if (snapshot.isLoading || snapshot.isRefreshing || snapshot.isLoadingMore || !snapshot.hasNextPage) {
            return
        }

        val nextPage = snapshot.currentPage + 1
        val (activeParam, rootOnlyParam) = snapshot.selectedFilter.toQueryParams()
        val queryParam = snapshot.searchQuery.trim().takeIf { it.isNotEmpty() }

        fetchJob = viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isLoadingMore = true,
                    loadMoreErrorRes = null
                )
            }

            getAdminCategoriesUseCase(
                page = nextPage,
                size = PAGE_SIZE,
                active = activeParam,
                rootOnly = rootOnlyParam,
                query = queryParam
            ).fold(
                onSuccess = { pageData ->
                    _uiState.update { state ->
                        val existingIds = state.visibleNodes.mapTo(mutableSetOf()) { it.category.id }
                        val appended = pageData.nodes.filter { it.category.id !in existingIds }
                        val autoExpanded = if (queryParam != null) {
                            appended
                                .filter { it.subcategories.isNotEmpty() }
                                .map { it.category.id }
                                .toSet() + state.expandedRootIds
                        } else {
                            state.expandedRootIds
                        }

                        state.copy(
                            isLoadingMore = false,
                            visibleNodes = state.visibleNodes + appended,
                            currentPage = pageData.page,
                            hasNextPage = pageData.hasNext,
                            expandedRootIds = autoExpanded,
                            totalCount = pageData.totalCategoriesCount,
                            activeCount = pageData.activeCategoriesCount,
                            inactiveCount = pageData.inactiveCategoriesCount,
                            loadMoreErrorRes = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update { state ->
                        state.copy(
                            isLoadingMore = false,
                            loadMoreErrorRes = error.toCategoryFailure().toStringRes()
                        )
                    }
                }
            )
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                revealedCategoryId = null,
                loadMoreErrorRes = null
            )
        }
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            loadCategories(isRefresh = true, scrollToTop = true)
        }
    }

    fun onFilterSelected(filter: CategoryFilter) {
        if (_uiState.value.selectedFilter == filter) return
        _uiState.update { state ->
            state.copy(
                selectedFilter = filter,
                revealedCategoryId = null,
                loadMoreErrorRes = null
            )
        }
        loadCategories(isRefresh = true, scrollToTop = true)
    }

    fun onToggleExpand(rootId: Long) {
        _uiState.update { state ->
            val nextExpanded = if (rootId in state.expandedRootIds) {
                state.expandedRootIds - rootId
            } else {
                state.expandedRootIds + rootId
            }
            state.copy(expandedRootIds = nextExpanded)
        }
    }

    fun onCategoryRevealChanged(categoryId: Long, isRevealed: Boolean) {
        _uiState.update { state ->
            val nextId = when {
                isRevealed -> categoryId
                state.revealedCategoryId == categoryId -> null
                else -> state.revealedCategoryId
            }
            state.copy(revealedCategoryId = nextId)
        }
    }

    fun onDismissBanner() {
        _uiState.update { it.copy(banner = null) }
    }

    // --- Add / Edit Bottom Sheet ---

    fun onOpenAddSheet() {
        _uiState.update { state ->
            state.copy(
                revealedCategoryId = null,
                banner = null,
                formSheet = CategoryFormSheetState(
                    availableParents = eligibleParents(
                        source = cachedActiveCategories.ifEmpty { flattenLoadedActive(state.visibleNodes) },
                        excludeCategoryId = null
                    )
                )
            )
        }
        refreshEligibleParents(excludeCategoryId = null)
    }

    fun onOpenEditSheet(category: AdminCategory) {
        _uiState.update { state ->
            state.copy(
                revealedCategoryId = null,
                banner = null,
                formSheet = CategoryFormSheetState(
                    editingCategoryId = category.id,
                    name = category.name,
                    description = category.description.orEmpty(),
                    parentId = category.parentId,
                    isActive = category.isActive,
                    availableParents = eligibleParents(
                        source = cachedActiveCategories.ifEmpty { flattenLoadedActive(state.visibleNodes) },
                        excludeCategoryId = category.id
                    )
                )
            )
        }
        refreshEligibleParents(excludeCategoryId = category.id)
    }

    private fun refreshEligibleParents(excludeCategoryId: Long?) {
        viewModelScope.launch {
            getEligibleParentCategoriesUseCase().onSuccess { activeList ->
                cachedActiveCategories = activeList
                _uiState.update { state ->
                    val sheet = state.formSheet ?: return@update state
                    if (sheet.editingCategoryId != excludeCategoryId) return@update state
                    state.copy(
                        formSheet = sheet.copy(
                            availableParents = eligibleParents(activeList, excludeCategoryId)
                        )
                    )
                }
            }
        }
    }

    fun onDismissFormSheet() {
        _uiState.update { it.copy(formSheet = null) }
    }

    fun onFormNameChanged(value: String) {
        _uiState.update { state ->
            val sheet = state.formSheet ?: return@update state
            state.copy(formSheet = sheet.copy(name = value, nameErrorRes = null, formErrorRes = null))
        }
    }

    fun onFormDescriptionChanged(value: String) {
        _uiState.update { state ->
            val sheet = state.formSheet ?: return@update state
            state.copy(formSheet = sheet.copy(description = value, descriptionErrorRes = null, formErrorRes = null))
        }
    }

    fun onFormParentSelected(parentId: Long?) {
        _uiState.update { state ->
            val sheet = state.formSheet ?: return@update state
            state.copy(formSheet = sheet.copy(parentId = parentId, formErrorRes = null))
        }
    }

    fun onFormActiveChanged(isActive: Boolean) {
        _uiState.update { state ->
            val sheet = state.formSheet ?: return@update state
            state.copy(formSheet = sheet.copy(isActive = isActive, formErrorRes = null))
        }
    }

    fun onSaveCategory() {
        val sheet = _uiState.value.formSheet ?: return
        if (sheet.isSaving) return

        val validation = validateCategoryInputUseCase(sheet.name, sheet.description)
        if (!validation.isValid) {
            _uiState.update { state ->
                state.copy(
                    formSheet = state.formSheet?.copy(
                        nameErrorRes = validation.nameError?.toStringRes(),
                        descriptionErrorRes = validation.descriptionError?.toStringRes()
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(formSheet = it.formSheet?.copy(isSaving = true, formErrorRes = null)) }

            val editingId = sheet.editingCategoryId
            val result = if (editingId == null) {
                createCategoryUseCase(
                    name = sheet.name,
                    description = sheet.description,
                    parentId = sheet.parentId
                )
            } else {
                updateCategoryUseCase(
                    id = editingId,
                    name = sheet.name,
                    description = sheet.description,
                    parentId = sheet.parentId,
                    isActive = sheet.isActive
                )
            }

            result.fold(
                onSuccess = {
                    val successMsg = if (editingId == null) {
                        R.string.admin_category_success_created
                    } else {
                        R.string.admin_category_success_updated
                    }
                    cachedActiveCategories = emptyList()
                    _uiState.update { state ->
                        state.copy(
                            formSheet = null,
                            banner = CategoryBannerMessage(successMsg, AppBannerVariant.SUCCESS)
                        )
                    }
                    loadCategories(isRefresh = true, scrollToTop = true)
                },
                onFailure = { error ->
                    val failure = error.toCategoryFailure()
                    _uiState.update { state ->
                        state.copy(
                            formSheet = state.formSheet?.copy(
                                isSaving = false,
                                nameErrorRes = if (failure == CategoryFailure.DUPLICATE_NAME) {
                                    R.string.admin_category_error_duplicate_name
                                } else {
                                    null
                                },
                                formErrorRes = if (failure != CategoryFailure.DUPLICATE_NAME) {
                                    failure.toStringRes()
                                } else {
                                    null
                                }
                            )
                        )
                    }
                    if (failure == CategoryFailure.NOT_FOUND) {
                        loadCategories(isRefresh = true)
                    }
                }
            )
        }
    }

    // --- Delete Confirmation & 409 Safe-Delete Guard ---

    fun onRequestDelete(category: AdminCategory) {
        _uiState.update { state ->
            state.copy(
                revealedCategoryId = null,
                banner = null,
                deleteDialog = CategoryDeleteDialogState(category = category)
            )
        }
    }

    fun onDismissDeleteDialog() {
        _uiState.update { it.copy(deleteDialog = null) }
    }

    fun onConfirmDelete() {
        val dialog = _uiState.value.deleteDialog ?: return
        if (dialog.isSubmitting) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(deleteDialog = it.deleteDialog?.copy(isSubmitting = true, errorRes = null))
            }

            deleteCategoryUseCase(dialog.category.id).fold(
                onSuccess = {
                    cachedActiveCategories = emptyList()
                    _uiState.update { state ->
                        state.copy(
                            deleteDialog = null,
                            banner = CategoryBannerMessage(
                                R.string.admin_category_success_deleted,
                                AppBannerVariant.SUCCESS
                            )
                        )
                    }
                    loadCategories(isRefresh = true)
                },
                onFailure = { error ->
                    val failure = error.toCategoryFailure()
                    if (failure == CategoryFailure.DELETE_BLOCKED) {
                        _uiState.update { state ->
                            state.copy(
                                deleteDialog = state.deleteDialog?.copy(
                                    isSubmitting = false,
                                    isBlocked = true,
                                    errorRes = null
                                )
                            )
                        }
                    } else {
                        _uiState.update { state ->
                            state.copy(
                                deleteDialog = state.deleteDialog?.copy(
                                    isSubmitting = false,
                                    errorRes = failure.toStringRes()
                                )
                            )
                        }
                    }
                }
            )
        }
    }

    fun onDeactivateInstead() {
        val dialog = _uiState.value.deleteDialog ?: return
        if (dialog.isSubmitting) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(deleteDialog = it.deleteDialog?.copy(isSubmitting = true, errorRes = null))
            }

            toggleCategoryStatusUseCase(dialog.category.id, isActive = false).fold(
                onSuccess = {
                    cachedActiveCategories = emptyList()
                    _uiState.update { state ->
                        state.copy(
                            deleteDialog = null,
                            banner = CategoryBannerMessage(
                                R.string.admin_category_success_deactivated,
                                AppBannerVariant.SUCCESS
                            )
                        )
                    }
                    loadCategories(isRefresh = true)
                },
                onFailure = { error ->
                    _uiState.update { state ->
                        state.copy(
                            deleteDialog = state.deleteDialog?.copy(
                                isSubmitting = false,
                                errorRes = error.toCategoryFailure().toStringRes()
                            )
                        )
                    }
                }
            )
        }
    }

    // --- Pure Helpers ---

    private fun CategoryFilter.toQueryParams(): Pair<Boolean?, Boolean> = when (this) {
        CategoryFilter.ALL -> null to false
        CategoryFilter.ACTIVE -> true to false
        CategoryFilter.INACTIVE -> false to false
        CategoryFilter.ROOT_ONLY -> null to true
    }

    private fun flattenLoadedActive(nodes: List<AdminCategoryNode>): List<AdminCategory> =
        buildList {
            nodes.forEach { node ->
                if (node.category.isActive) add(node.category)
                node.subcategories.filter { it.isActive }.forEach(::add)
            }
        }

    private fun eligibleParents(
        source: List<AdminCategory>,
        excludeCategoryId: Long?
    ): List<AdminCategory> {
        val excludedIds = mutableSetOf<Long>()
        if (excludeCategoryId != null) {
            excludedIds.add(excludeCategoryId)
            val queue = ArrayDeque<Long>()
            queue.add(excludeCategoryId)
            while (queue.isNotEmpty()) {
                val current = queue.removeFirst()
                source.filter { it.parentId == current }.forEach { child ->
                    if (excludedIds.add(child.id)) {
                        queue.add(child.id)
                    }
                }
            }
        }
        return source
            .filter { it.isActive && it.id !in excludedIds }
            .sortedBy { it.name.lowercase() }
    }

    private fun Throwable.toCategoryFailure(): CategoryFailure =
        (this as? CategoryDomainException)?.failure ?: CategoryFailure.SERVER

    @StringRes
    private fun CategoryNameError.toStringRes(): Int = when (this) {
        CategoryNameError.REQUIRED -> R.string.admin_category_error_name_required
        CategoryNameError.TOO_LONG -> R.string.admin_category_error_name_too_long
    }

    @StringRes
    private fun CategoryDescriptionError.toStringRes(): Int = when (this) {
        CategoryDescriptionError.TOO_LONG -> R.string.admin_category_error_description_too_long
    }

    @StringRes
    private fun CategoryFailure.toStringRes(): Int = when (this) {
        CategoryFailure.DUPLICATE_NAME -> R.string.admin_category_error_duplicate_name
        CategoryFailure.DELETE_BLOCKED -> R.string.admin_category_delete_blocked_body
        CategoryFailure.HAS_ACTIVE_CHILDREN -> R.string.admin_category_error_has_active_children
        CategoryFailure.INACTIVE_PARENT -> R.string.admin_category_error_inactive_parent
        CategoryFailure.CIRCULAR_HIERARCHY -> R.string.admin_category_error_circular_hierarchy
        CategoryFailure.INVALID_INPUT -> R.string.admin_category_error_invalid_input
        CategoryFailure.UNAUTHORIZED -> R.string.admin_category_error_unauthorized
        CategoryFailure.FORBIDDEN -> R.string.admin_category_error_forbidden
        CategoryFailure.NOT_FOUND -> R.string.admin_category_error_not_found
        CategoryFailure.NETWORK -> R.string.login_error_network
        CategoryFailure.SERVER -> R.string.login_error_server
        CategoryFailure.CONFIGURATION -> R.string.login_error_configuration
    }

    companion object {
        const val PAGE_SIZE = 10
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}
