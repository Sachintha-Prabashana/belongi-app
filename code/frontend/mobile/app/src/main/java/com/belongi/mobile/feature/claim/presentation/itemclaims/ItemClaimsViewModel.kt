package com.belongi.mobile.feature.claim.presentation.itemclaims

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.belongi.mobile.feature.claim.domain.model.ClaimDomainException
import com.belongi.mobile.feature.claim.domain.model.ClaimFailure
import com.belongi.mobile.feature.claim.domain.usecase.GetItemClaimsUseCase
import com.belongi.mobile.feature.claim.presentation.toMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ItemClaimsViewModel @Inject constructor(
    private val getItemClaimsUseCase: GetItemClaimsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ItemClaimsUiState())
    val uiState: StateFlow<ItemClaimsUiState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null

    fun initialize(itemId: Long, itemTitle: String, forceRefresh: Boolean = false) {
        val alreadyInitialized = _uiState.value.itemId == itemId && !_uiState.value.isLoading
        if (alreadyInitialized && !forceRefresh) return

        _uiState.update {
            it.copy(
                itemId = itemId,
                itemTitle = itemTitle
            )
        }
        loadFirstPage(scrollToTop = false)
    }

    fun onFilterSelected(filter: ItemClaimsFilter) {
        if (_uiState.value.selectedFilter == filter) return
        _uiState.update { it.copy(selectedFilter = filter) }
        loadFirstPage(scrollToTop = true)
    }

    fun loadFirstPage(scrollToTop: Boolean) {
        val itemId = _uiState.value.itemId
        if (itemId <= 0L) return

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

            getItemClaimsUseCase(
                itemId = itemId,
                page = 0,
                size = GetItemClaimsUseCase.DEFAULT_PAGE_SIZE,
                status = filter.wireStatus
            ).fold(
                onSuccess = { page ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            claims = page.claims,
                            totalElements = page.totalElements,
                            currentPage = page.page,
                            hasNextPage = page.hasNext,
                            scrollToTopSignal = if (scrollToTop) {
                                it.scrollToTopSignal + 1
                            } else {
                                it.scrollToTopSignal
                            }
                        )
                    }
                },
                onFailure = { err ->
                    val failure = (err as? ClaimDomainException)?.failure ?: ClaimFailure.SERVER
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
        if (state.itemId <= 0L || state.isLoading || state.isLoadingMore || !state.hasNextPage) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true, loadMoreErrorRes = null) }
            val nextPage = state.currentPage + 1

            getItemClaimsUseCase(
                itemId = state.itemId,
                page = nextPage,
                size = GetItemClaimsUseCase.DEFAULT_PAGE_SIZE,
                status = state.selectedFilter.wireStatus
            ).fold(
                onSuccess = { page ->
                    _uiState.update { current ->
                        val merged = (current.claims + page.claims).distinctBy { it.id }
                        current.copy(
                            isLoadingMore = false,
                            claims = merged,
                            totalElements = page.totalElements,
                            currentPage = page.page,
                            hasNextPage = page.hasNext
                        )
                    }
                },
                onFailure = { err ->
                    val failure = (err as? ClaimDomainException)?.failure ?: ClaimFailure.SERVER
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
}
