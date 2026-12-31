package com.belongi.mobile.feature.claim.presentation.myclaims

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.belongi.mobile.feature.claim.domain.model.ClaimDomainException
import com.belongi.mobile.feature.claim.domain.model.ClaimFailure
import com.belongi.mobile.feature.claim.domain.usecase.GetMyClaimsUseCase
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
class MyClaimsViewModel @Inject constructor(
    private val getMyClaimsUseCase: GetMyClaimsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyClaimsUiState())
    val uiState: StateFlow<MyClaimsUiState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null

    init {
        loadFirstPage(scrollToTop = false)
    }

    fun onFilterSelected(filter: MyClaimsFilter) {
        if (_uiState.value.selectedFilter == filter) return
        _uiState.update { it.copy(selectedFilter = filter) }
        loadFirstPage(scrollToTop = true)
    }

    fun loadFirstPage(scrollToTop: Boolean) {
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

            getMyClaimsUseCase(
                page = 0,
                size = GetMyClaimsUseCase.DEFAULT_PAGE_SIZE,
                status = filter.wireStatus
            ).fold(
                onSuccess = { response ->
                    val page = response.pagedClaims
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            claims = page.claims,
                            currentPage = page.page,
                            hasNextPage = page.hasNext,
                            totalCount = response.totalCount,
                            pendingCount = response.pendingCount,
                            approvedCount = response.approvedCount,
                            completedCount = response.completedCount,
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
        if (state.isLoading || state.isLoadingMore || !state.hasNextPage) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true, loadMoreErrorRes = null) }
            val nextPage = state.currentPage + 1

            getMyClaimsUseCase(
                page = nextPage,
                size = GetMyClaimsUseCase.DEFAULT_PAGE_SIZE,
                status = state.selectedFilter.wireStatus
            ).fold(
                onSuccess = { response ->
                    val page = response.pagedClaims
                    _uiState.update { current ->
                        val merged = (current.claims + page.claims).distinctBy { it.id }
                        current.copy(
                            isLoadingMore = false,
                            claims = merged,
                            currentPage = page.page,
                            hasNextPage = page.hasNext,
                            totalCount = response.totalCount,
                            pendingCount = response.pendingCount,
                            approvedCount = response.approvedCount,
                            completedCount = response.completedCount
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
