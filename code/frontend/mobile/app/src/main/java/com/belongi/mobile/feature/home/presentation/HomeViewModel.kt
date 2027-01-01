package com.belongi.mobile.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.belongi.mobile.feature.auth.domain.model.AuthSessionStatus
import com.belongi.mobile.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import com.belongi.mobile.feature.home.domain.usecase.GetHomeFeedUseCase
import com.belongi.mobile.feature.item.domain.model.ItemDomainException
import com.belongi.mobile.feature.item.domain.model.ItemFailure
import com.belongi.mobile.feature.item.presentation.toMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getHomeFeedUseCase: GetHomeFeedUseCase,
    private val observeAuthSessionUseCase: ObserveAuthSessionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadHomeFeed(isRefresh = false)
    }

    fun loadHomeFeed(
        isRefresh: Boolean = false,
        forceRefreshCategories: Boolean = false
    ) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val session = observeAuthSessionUseCase().first { it !is AuthSessionStatus.Loading }
            val isAdmin = (session as? AuthSessionStatus.Authenticated)?.user?.isAdmin == true

            _uiState.update {
                val hasContent = it.categories.isNotEmpty() ||
                    it.recentFound.isNotEmpty() ||
                    it.recentLost.isNotEmpty()
                it.copy(
                    isAdmin = isAdmin,
                    isLoading = !isRefresh && !hasContent,
                    isRefreshing = isRefresh,
                    loadErrorRes = null
                )
            }

            getHomeFeedUseCase(
                city = _uiState.value.selectedCity,
                includeMyLatestReport = !isAdmin,
                forceRefreshCategories = forceRefreshCategories
            ).fold(
                onSuccess = { snapshot ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            loadErrorRes = null,
                            stats = snapshot.stats,
                            categories = snapshot.categories,
                            recentFound = snapshot.recentFound,
                            recentLost = snapshot.recentLost,
                            latestMyReport = snapshot.latestMyReport,
                            myTotalReportsCount = snapshot.myTotalReportsCount,
                            myPendingClaimsCount = snapshot.myPendingClaimsCount,
                            myApprovedClaimsCount = snapshot.myApprovedClaimsCount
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
            loadHomeFeed(isRefresh = true)
        }
    }
}
