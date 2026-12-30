package com.belongi.mobile.feature.admin.item.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.belongi.mobile.R
import com.belongi.mobile.feature.admin.item.domain.usecase.GetAdminItemsPageUseCase
import com.belongi.mobile.feature.admin.item.domain.usecase.ModerateItemStatusUseCase
import com.belongi.mobile.feature.item.domain.model.ItemDomainException
import com.belongi.mobile.feature.item.domain.model.ItemFailure
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemSummary
import com.belongi.mobile.feature.item.presentation.toMessageRes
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
class AdminItemsViewModel @Inject constructor(
    private val getAdminItemsPageUseCase: GetAdminItemsPageUseCase,
    private val moderateItemStatusUseCase: ModerateItemStatusUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminItemsUiState())
    val uiState: StateFlow<AdminItemsUiState> = _uiState.asStateFlow()

    private var searchDebounceJob: Job? = null
    private var fetchJob: Job? = null

    init {
        loadItems(isRefresh = false, scrollToTop = false)
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            loadItems(isRefresh = false, scrollToTop = true)
        }
    }

    fun onFilterSelected(filter: AdminItemsFilter) {
        if (_uiState.value.selectedFilter == filter) return
        _uiState.update { it.copy(selectedFilter = filter, banner = null) }
        loadItems(isRefresh = false, scrollToTop = true)
    }

    fun onClearFilters() {
        searchDebounceJob?.cancel()
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedFilter = AdminItemsFilter.ALL,
                banner = null
            )
        }
        loadItems(isRefresh = false, scrollToTop = true)
    }

    fun loadItems(
        isRefresh: Boolean = false,
        scrollToTop: Boolean = false
    ) {
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            val snapshot = _uiState.value
            _uiState.update {
                it.copy(
                    isLoading = !isRefresh,
                    isRefreshing = isRefresh,
                    isLoadingMore = false,
                    loadErrorRes = null,
                    loadMoreErrorRes = null
                )
            }

            getAdminItemsPageUseCase(
                page = 0,
                size = PAGE_SIZE,
                type = snapshot.selectedFilter.type,
                status = snapshot.selectedFilter.status,
                query = snapshot.searchQuery
            ).fold(
                onSuccess = { paged ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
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
                            isRefreshing = false,
                            loadErrorRes = failure.toMessageRes()
                        )
                    }
                }
            )
        }
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (state.isLoading || state.isRefreshing || state.isLoadingMore || !state.hasNextPage) return

        fetchJob = viewModelScope.launch {
            val nextPage = state.currentPage + 1
            _uiState.update { it.copy(isLoadingMore = true, loadMoreErrorRes = null) }

            getAdminItemsPageUseCase(
                page = nextPage,
                size = PAGE_SIZE,
                type = state.selectedFilter.type,
                status = state.selectedFilter.status,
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

    fun onRequestRemove(item: ItemSummary) {
        _uiState.update { it.copy(pendingRemoveItem = item) }
    }

    fun onDismissRemoveDialog() {
        if (_uiState.value.mutatingItemId != null) return
        _uiState.update { it.copy(pendingRemoveItem = null) }
    }

    fun onConfirmRemove() {
        val target = _uiState.value.pendingRemoveItem ?: return
        moderateStatus(target.id, ItemStatus.REMOVED)
    }

    fun onModerateStatus(itemId: Long, targetStatus: ItemStatus) {
        moderateStatus(itemId, targetStatus)
    }

    private fun moderateStatus(itemId: Long, targetStatus: ItemStatus) {
        if (_uiState.value.mutatingItemId != null) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    mutatingItemId = itemId,
                    pendingRemoveItem = null,
                    banner = null
                )
            }

            moderateItemStatusUseCase(id = itemId, targetStatus = targetStatus).fold(
                onSuccess = { updated ->
                    val successRes = when (updated.status) {
                        ItemStatus.REMOVED -> R.string.admin_items_success_removed
                        ItemStatus.CLOSED -> R.string.admin_items_success_closed
                        else -> R.string.admin_items_success_restored
                    }

                    _uiState.update { state ->
                        val activeStatusFilter = state.selectedFilter.status
                        val keepInList = activeStatusFilter == null || activeStatusFilter == updated.status
                        val updatedItems = if (keepInList) {
                            state.items.map { existing ->
                                if (existing.id == updated.id) {
                                    existing.copy(status = updated.status)
                                } else {
                                    existing
                                }
                            }
                        } else {
                            state.items.filterNot { it.id == updated.id }
                        }
                        val updatedTotal = if (!keepInList && state.totalElements > 0L) {
                            state.totalElements - 1L
                        } else {
                            state.totalElements
                        }

                        state.copy(
                            mutatingItemId = null,
                            items = updatedItems,
                            totalElements = updatedTotal,
                            banner = AdminItemsBanner(
                                messageRes = successRes,
                                variant = AppBannerVariant.SUCCESS
                            )
                        )
                    }
                },
                onFailure = { err ->
                    val failure = (err as? ItemDomainException)?.failure ?: ItemFailure.SERVER
                    _uiState.update {
                        it.copy(
                            mutatingItemId = null,
                            banner = AdminItemsBanner(
                                messageRes = failure.toMessageRes(),
                                variant = AppBannerVariant.ERROR
                            )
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
