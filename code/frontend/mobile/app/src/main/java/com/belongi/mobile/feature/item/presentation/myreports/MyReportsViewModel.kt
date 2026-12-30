package com.belongi.mobile.feature.item.presentation.myreports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.belongi.mobile.feature.item.domain.model.ItemDomainException
import com.belongi.mobile.feature.item.domain.model.ItemFailure
import com.belongi.mobile.feature.item.domain.usecase.GetMyItemsUseCase
import com.belongi.mobile.feature.item.presentation.toMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyReportsViewModel @Inject constructor(
    private val getMyItemsUseCase: GetMyItemsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyReportsUiState())
    val uiState: StateFlow<MyReportsUiState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null

    init {
        loadFirstPage(scrollToTop = false)
    }

    fun onFilterSelected(filter: MyReportsFilter) {
        if (_uiState.value.selectedFilter == filter) return
        _uiState.update { it.copy(selectedFilter = filter) }
        loadFirstPage(scrollToTop = true)
    }

    fun loadFirstPage(scrollToTop: Boolean = false) {
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            val filter = _uiState.value.selectedFilter
            _uiState.update {
                it.copy(
                    isLoading = true,
                    isLoadingMore = false,
                    loadErrorRes = null,
                    loadMoreErrorRes = null
                )
            }

            getMyItemsUseCase(
                page = 0,
                size = PAGE_SIZE,
                type = filter.type,
                status = filter.status
            ).fold(
                onSuccess = { result ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            items = result.pagedItems.items,
                            totalCount = result.totalCount,
                            openCount = result.openCount,
                            closedCount = result.closedCount,
                            resolvedCount = result.resolvedCount,
                            currentPage = result.pagedItems.page,
                            hasNextPage = result.pagedItems.hasNext,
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

            getMyItemsUseCase(
                page = nextPage,
                size = PAGE_SIZE,
                type = state.selectedFilter.type,
                status = state.selectedFilter.status
            ).fold(
                onSuccess = { result ->
                    _uiState.update { current ->
                        val existingIds = current.items.asSequence().map { it.id }.toHashSet()
                        val uniqueNew = result.pagedItems.items.filterNot { it.id in existingIds }
                        current.copy(
                            isLoadingMore = false,
                            items = current.items + uniqueNew,
                            totalCount = result.totalCount,
                            openCount = result.openCount,
                            closedCount = result.closedCount,
                            resolvedCount = result.resolvedCount,
                            currentPage = result.pagedItems.page,
                            hasNextPage = result.pagedItems.hasNext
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
    }
}
