package com.belongi.mobile.feature.item.presentation.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.belongi.mobile.feature.category.domain.usecase.GetActiveCategoryTreeUseCase
import com.belongi.mobile.feature.item.domain.model.ItemDomainException
import com.belongi.mobile.feature.item.domain.model.ItemFailure
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.domain.usecase.GetExploreItemsUseCase
import com.belongi.mobile.feature.item.presentation.toMessageRes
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
class ExploreViewModel @Inject constructor(
    private val getExploreItemsUseCase: GetExploreItemsUseCase,
    private val getActiveCategoryTreeUseCase: GetActiveCategoryTreeUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    private var initialized = false
    private var searchDebounceJob: Job? = null
    private var fetchJob: Job? = null

    fun initialize(initial: ExploreInitialFilter) {
        if (initialized) return
        initialized = true

        _uiState.update {
            it.copy(
                selectedType = initial.type,
                selectedCategoryId = initial.categoryId,
                selectedCity = initial.city?.trim()?.takeIf { c -> c.isNotEmpty() },
                searchQuery = initial.query.orEmpty()
            )
        }
        loadCategories()
        loadFirstPage(scrollToTop = false)
    }

    private fun loadCategories() {
        viewModelScope.launch {
            getActiveCategoryTreeUseCase().onSuccess { tree ->
                _uiState.update { it.copy(categories = tree) }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            loadFirstPage(scrollToTop = true)
        }
    }

    fun onTypeSelected(type: ItemType?) {
        if (_uiState.value.selectedType == type) return
        _uiState.update { it.copy(selectedType = type) }
        loadFirstPage(scrollToTop = true)
    }

    fun onCategorySelected(categoryId: Long?) {
        val changed = _uiState.value.selectedCategoryId != categoryId
        _uiState.update {
            it.copy(
                selectedCategoryId = categoryId,
                isCategorySheetOpen = false
            )
        }
        if (changed) {
            loadFirstPage(scrollToTop = true)
        }
    }

    fun onOpenCategorySheet() {
        _uiState.update { it.copy(isCategorySheetOpen = true) }
    }

    fun onDismissCategorySheet() {
        _uiState.update { it.copy(isCategorySheetOpen = false) }
    }

    fun onOpenLocationSheet() {
        _uiState.update { it.copy(isLocationSheetOpen = true) }
    }

    fun onDismissLocationSheet() {
        _uiState.update { it.copy(isLocationSheetOpen = false) }
    }

    fun onCitySelected(city: String?) {
        val normalized = city?.trim()?.takeIf { it.isNotEmpty() }
        val changed = _uiState.value.selectedCity != normalized
        _uiState.update {
            it.copy(
                selectedCity = normalized,
                isLocationSheetOpen = false
            )
        }
        if (changed) {
            loadFirstPage(scrollToTop = true)
        }
    }

    fun onClearAllFilters() {
        searchDebounceJob?.cancel()
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedType = null,
                selectedCategoryId = null,
                selectedCity = null
            )
        }
        loadFirstPage(scrollToTop = true)
    }

    fun onToggleViewMode(isGrid: Boolean) {
        _uiState.update { it.copy(isGridMode = isGrid) }
    }

    fun loadFirstPage(scrollToTop: Boolean = false) {
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            val snapshot = _uiState.value
            _uiState.update {
                it.copy(
                    isLoading = true,
                    isLoadingMore = false,
                    loadErrorRes = null,
                    loadMoreErrorRes = null
                )
            }

            getExploreItemsUseCase(
                page = 0,
                size = PAGE_SIZE,
                type = snapshot.selectedType,
                categoryId = snapshot.selectedCategoryId,
                city = snapshot.selectedCity,
                query = snapshot.searchQuery
            ).fold(
                onSuccess = { paged ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            items = paged.items,
                            totalElements = paged.totalElements,
                            currentPage = paged.page,
                            hasNextPage = paged.hasNext,
                            scrollToTopSignal = if (scrollToTop) it.scrollToTopSignal + 1 else it.scrollToTopSignal
                        )
                    }
                },
                onFailure = { err ->
                    val failure = (err as? ItemDomainException)?.failure ?: ItemFailure.SERVER
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadErrorRes = failure.toMessageRes()
                        )
                    }
                }
            )
        }
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || !state.hasNextPage) return

        fetchJob = viewModelScope.launch {
            val nextPage = state.currentPage + 1
            _uiState.update { it.copy(isLoadingMore = true, loadMoreErrorRes = null) }

            getExploreItemsUseCase(
                page = nextPage,
                size = PAGE_SIZE,
                type = state.selectedType,
                categoryId = state.selectedCategoryId,
                city = state.selectedCity,
                query = state.searchQuery
            ).fold(
                onSuccess = { paged ->
                    _uiState.update { current ->
                        val existingIds = current.items.asSequence().map { it.id }.toHashSet()
                        val uniqueNew = paged.items.filterNot { it.id in existingIds }
                        current.copy(
                            isLoadingMore = false,
                            items = current.items + uniqueNew,
                            totalElements = paged.totalElements,
                            currentPage = paged.page,
                            hasNextPage = paged.hasNext
                        )
                    }
                },
                onFailure = { err ->
                    val failure = (err as? ItemDomainException)?.failure ?: ItemFailure.SERVER
                    _uiState.update {
                        it.copy(
                            isLoadingMore = false,
                            loadMoreErrorRes = failure.toMessageRes()
                        )
                    }
                }
            )
        }
    }

    companion object {
        const val PAGE_SIZE = 10
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}
