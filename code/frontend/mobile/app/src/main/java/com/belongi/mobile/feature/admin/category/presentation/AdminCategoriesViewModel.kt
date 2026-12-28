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
import com.belongi.mobile.feature.admin.category.domain.usecase.ToggleCategoryStatusUseCase
import com.belongi.mobile.feature.admin.category.domain.usecase.UpdateCategoryUseCase
import com.belongi.mobile.feature.admin.category.domain.usecase.ValidateCategoryInputUseCase
import com.belongi.mobile.ui.components.AppBannerVariant
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminCategoriesViewModel @Inject constructor(
    private val getAdminCategoriesUseCase: GetAdminCategoriesUseCase,
    private val validateCategoryInputUseCase: ValidateCategoryInputUseCase,
    private val createCategoryUseCase: CreateCategoryUseCase,
    private val updateCategoryUseCase: UpdateCategoryUseCase,
    private val toggleCategoryStatusUseCase: ToggleCategoryStatusUseCase,
    private val deleteCategoryUseCase: DeleteCategoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminCategoriesUiState())
    val uiState: StateFlow<AdminCategoriesUiState> = _uiState.asStateFlow()

    init {
        loadCategories(isRefresh = false)
    }

    fun loadCategories(isRefresh: Boolean = true) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isLoading = !isRefresh && state.allCategories.isEmpty(),
                    isRefreshing = isRefresh,
                    loadErrorRes = if (state.allCategories.isEmpty()) null else state.loadErrorRes,
                    revealedCategoryId = null
                )
            }

            getAdminCategoriesUseCase(active = null).fold(
                onSuccess = { categories ->
                    val sorted = categories.sortedBy { it.name.lowercase() }
                    _uiState.update { state ->
                        val activeCount = sorted.count { it.isActive }
                        val inactiveCount = sorted.size - activeCount
                        val (nodes, autoExpanded) = buildVisibleNodes(
                            all = sorted,
                            filter = state.selectedFilter,
                            query = state.searchQuery,
                            expandedRootIds = state.expandedRootIds
                        )
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            allCategories = sorted,
                            visibleNodes = nodes,
                            expandedRootIds = autoExpanded,
                            totalCount = sorted.size,
                            activeCount = activeCount,
                            inactiveCount = inactiveCount,
                            loadErrorRes = null
                        )
                    }
                },
                onFailure = { error ->
                    val failure = error.toCategoryFailure()
                    _uiState.update { state ->
                        val messageRes = failure.toStringRes()
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            loadErrorRes = if (state.allCategories.isEmpty()) messageRes else null,
                            banner = if (state.allCategories.isNotEmpty()) {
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

    fun onSearchQueryChanged(query: String) {
        _uiState.update { state ->
            val (nodes, expanded) = buildVisibleNodes(
                all = state.allCategories,
                filter = state.selectedFilter,
                query = query,
                expandedRootIds = state.expandedRootIds
            )
            state.copy(
                searchQuery = query,
                visibleNodes = nodes,
                expandedRootIds = expanded,
                revealedCategoryId = null
            )
        }
    }

    fun onFilterSelected(filter: CategoryFilter) {
        _uiState.update { state ->
            val (nodes, expanded) = buildVisibleNodes(
                all = state.allCategories,
                filter = filter,
                query = state.searchQuery,
                expandedRootIds = state.expandedRootIds
            )
            state.copy(
                selectedFilter = filter,
                visibleNodes = nodes,
                expandedRootIds = expanded,
                revealedCategoryId = null
            )
        }
    }

    fun onToggleExpand(rootId: Long) {
        _uiState.update { state ->
            val nextExpanded = if (rootId in state.expandedRootIds) {
                state.expandedRootIds - rootId
            } else {
                state.expandedRootIds + rootId
            }
            val (nodes, _) = buildVisibleNodes(
                all = state.allCategories,
                filter = state.selectedFilter,
                query = state.searchQuery,
                expandedRootIds = nextExpanded
            )
            state.copy(expandedRootIds = nextExpanded, visibleNodes = nodes)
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
                    availableParents = eligibleParents(state.allCategories, excludeCategoryId = null)
                )
            )
        }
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
                    availableParents = eligibleParents(state.allCategories, excludeCategoryId = category.id)
                )
            )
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
                    _uiState.update { state ->
                        state.copy(
                            formSheet = null,
                            banner = CategoryBannerMessage(successMsg, AppBannerVariant.SUCCESS)
                        )
                    }
                    loadCategories(isRefresh = true)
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

    // --- Pure Hierarchy & Filtering Helpers ---

    private fun buildVisibleNodes(
        all: List<AdminCategory>,
        filter: CategoryFilter,
        query: String,
        expandedRootIds: Set<Long>
    ): Pair<List<AdminCategoryNode>, Set<Long>> {
        val normalizedQuery = query.trim().lowercase()
        val childrenByParent = all
            .filter { it.parentId != null }
            .groupBy { it.parentId!! }
            .mapValues { (_, list) -> list.sortedBy { it.name.lowercase() } }

        val roots = all.filter { it.parentId == null }.sortedBy { it.name.lowercase() }
        val resultNodes = mutableListOf<AdminCategoryNode>()
        val nextExpanded = expandedRootIds.toMutableSet()

        fun matchesFilter(category: AdminCategory): Boolean = when (filter) {
            CategoryFilter.ALL -> true
            CategoryFilter.ACTIVE -> category.isActive
            CategoryFilter.INACTIVE -> !category.isActive
            CategoryFilter.ROOT_ONLY -> category.isRoot
        }

        fun matchesQuery(category: AdminCategory): Boolean {
            if (normalizedQuery.isEmpty()) return true
            return category.name.contains(normalizedQuery, ignoreCase = true) ||
                category.description.orEmpty().contains(normalizedQuery, ignoreCase = true)
        }

        for (root in roots) {
            val allChildren = if (filter == CategoryFilter.ROOT_ONLY) {
                emptyList()
            } else {
                childrenByParent[root.id].orEmpty()
            }

            val visibleChildren = allChildren.filter { matchesFilter(it) && matchesQuery(it) }
            val rootMatches = matchesFilter(root) && matchesQuery(root)

            if (rootMatches || visibleChildren.isNotEmpty()) {
                if (normalizedQuery.isNotEmpty() && visibleChildren.isNotEmpty()) {
                    nextExpanded.add(root.id)
                }
                resultNodes.add(
                    AdminCategoryNode(
                        category = root,
                        subcategories = if (filter == CategoryFilter.ROOT_ONLY) {
                            emptyList()
                        } else if (rootMatches && normalizedQuery.isEmpty() && filter == CategoryFilter.ALL) {
                            allChildren
                        } else {
                            visibleChildren
                        }
                    )
                )
            }
        }

        return resultNodes to nextExpanded
    }

    private fun eligibleParents(
        all: List<AdminCategory>,
        excludeCategoryId: Long?
    ): List<AdminCategory> {
        val excludedIds = mutableSetOf<Long>()
        if (excludeCategoryId != null) {
            excludedIds.add(excludeCategoryId)
            val queue = ArrayDeque<Long>()
            queue.add(excludeCategoryId)
            while (queue.isNotEmpty()) {
                val current = queue.removeFirst()
                all.filter { it.parentId == current }.forEach { child ->
                    if (excludedIds.add(child.id)) {
                        queue.add(child.id)
                    }
                }
            }
        }
        return all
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
}
