package com.belongi.mobile.feature.item.presentation.detail

import androidx.annotation.StringRes
import com.belongi.mobile.feature.item.domain.model.ItemDetail

data class ItemDetailUiState(
    val isLoading: Boolean = true,
    val item: ItemDetail? = null,
    val isAdminViewer: Boolean = false,
    val incomingClaimsCount: Long = 0L,
    @param:StringRes val loadErrorRes: Int? = null,
    val isMutatingStatus: Boolean = false,
    val isDeleteDialogVisible: Boolean = false,
    val isDeleting: Boolean = false,
    @param:StringRes val successBannerRes: Int? = null,
    @param:StringRes val infoBannerRes: Int? = null,
    @param:StringRes val errorBannerRes: Int? = null
)

sealed interface ItemDetailEvent {
    data object ItemDeleted : ItemDetailEvent
}
