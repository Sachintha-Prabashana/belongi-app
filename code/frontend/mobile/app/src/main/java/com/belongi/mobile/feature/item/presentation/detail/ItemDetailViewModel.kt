package com.belongi.mobile.feature.item.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.belongi.mobile.R
import com.belongi.mobile.feature.auth.domain.model.AuthSessionStatus
import com.belongi.mobile.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import com.belongi.mobile.feature.claim.domain.usecase.GetItemClaimsUseCase
import com.belongi.mobile.feature.item.domain.model.ItemDomainException
import com.belongi.mobile.feature.item.domain.model.ItemFailure
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.domain.usecase.DeleteItemUseCase
import com.belongi.mobile.feature.item.domain.usecase.GetItemDetailUseCase
import com.belongi.mobile.feature.item.domain.usecase.UpdateItemStatusUseCase
import com.belongi.mobile.feature.item.presentation.toMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ItemDetailViewModel @Inject constructor(
    private val getItemDetailUseCase: GetItemDetailUseCase,
    private val updateItemStatusUseCase: UpdateItemStatusUseCase,
    private val deleteItemUseCase: DeleteItemUseCase,
    private val getItemClaimsUseCase: GetItemClaimsUseCase,
    private val observeAuthSessionUseCase: ObserveAuthSessionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ItemDetailUiState())
    val uiState: StateFlow<ItemDetailUiState> = _uiState.asStateFlow()

    private val _events = Channel<ItemDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var currentItemId: Long? = null

    fun loadItem(
        itemId: Long,
        forceRefresh: Boolean = false,
        showUpdatedBanner: Boolean = false
    ) {
        if (!forceRefresh && currentItemId == itemId && _uiState.value.item != null) {
            return
        }
        currentItemId = itemId

        viewModelScope.launch {
            val session = observeAuthSessionUseCase().first { it !is AuthSessionStatus.Loading }
            val isAdmin = (session as? AuthSessionStatus.Authenticated)?.user?.isAdmin == true

            _uiState.update {
                it.copy(
                    isLoading = it.item == null,
                    isAdminViewer = isAdmin,
                    loadErrorRes = null,
                    errorBannerRes = null,
                    successBannerRes = if (showUpdatedBanner) {
                        R.string.item_detail_updated_success
                    } else {
                        it.successBannerRes
                    }
                )
            }

            getItemDetailUseCase(itemId).fold(
                onSuccess = { detail ->
                    val claimsCount = if (detail.itemType == ItemType.FOUND && (detail.isOwner || isAdmin)) {
                        getItemClaimsUseCase(itemId = detail.id, page = 0, size = 1)
                            .getOrNull()?.totalElements ?: 0L
                    } else {
                        0L
                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            item = detail,
                            incomingClaimsCount = claimsCount,
                            loadErrorRes = null
                        )
                    }
                },
                onFailure = { err ->
                    val failure = (err as? ItemDomainException)?.failure ?: ItemFailure.SERVER
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadErrorRes = if (it.item == null) failure.toMessageRes() else null,
                            errorBannerRes = if (it.item != null) failure.toMessageRes() else null
                        )
                    }
                }
            )
        }
    }

    fun onToggleStatusClicked() {
        val current = _uiState.value.item ?: return
        if (_uiState.value.isMutatingStatus || current.status == ItemStatus.RESOLVED) return

        val nextStatus = if (current.status == ItemStatus.OPEN) {
            ItemStatus.CLOSED
        } else {
            ItemStatus.OPEN
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isMutatingStatus = true,
                    errorBannerRes = null,
                    successBannerRes = null,
                    infoBannerRes = null
                )
            }

            updateItemStatusUseCase(id = current.id, targetStatus = nextStatus).fold(
                onSuccess = { updated ->
                    _uiState.update {
                        it.copy(
                            isMutatingStatus = false,
                            item = updated,
                            successBannerRes = if (updated.status == ItemStatus.CLOSED) {
                                R.string.item_detail_status_closed_success
                            } else {
                                R.string.item_detail_status_reopened_success
                            }
                        )
                    }
                },
                onFailure = { err ->
                    val failure = (err as? ItemDomainException)?.failure ?: ItemFailure.SERVER
                    _uiState.update {
                        it.copy(
                            isMutatingStatus = false,
                            errorBannerRes = failure.toMessageRes()
                        )
                    }
                }
            )
        }
    }

    fun onRequestDelete() {
        _uiState.update { it.copy(isDeleteDialogVisible = true) }
    }

    fun onDismissDeleteDialog() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(isDeleteDialogVisible = false) }
    }

    fun onConfirmDelete() {
        val item = _uiState.value.item ?: return
        if (_uiState.value.isDeleting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, errorBannerRes = null) }
            deleteItemUseCase(item.id).fold(
                onSuccess = {
                    _uiState.update { it.copy(isDeleting = false, isDeleteDialogVisible = false) }
                    _events.send(ItemDetailEvent.ItemDeleted)
                },
                onFailure = { err ->
                    val failure = (err as? ItemDomainException)?.failure ?: ItemFailure.SERVER
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            isDeleteDialogVisible = false,
                            errorBannerRes = failure.toMessageRes()
                        )
                    }
                }
            )
        }
    }

    fun onShowNoPhoneInfo() {
        _uiState.update {
            it.copy(
                infoBannerRes = R.string.item_detail_no_phone_info,
                errorBannerRes = null,
                successBannerRes = null
            )
        }
    }
}
