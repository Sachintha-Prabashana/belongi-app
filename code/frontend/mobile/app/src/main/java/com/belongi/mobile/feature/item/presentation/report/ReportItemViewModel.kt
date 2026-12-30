package com.belongi.mobile.feature.item.presentation.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.belongi.mobile.R
import com.belongi.mobile.feature.category.domain.usecase.GetActiveCategoryTreeUseCase
import com.belongi.mobile.feature.item.domain.model.CreateItemDraft
import com.belongi.mobile.feature.item.domain.model.ItemDomainException
import com.belongi.mobile.feature.item.domain.model.ItemFailure
import com.belongi.mobile.feature.item.domain.model.UpdateItemDraft
import com.belongi.mobile.feature.item.domain.repository.ItemRepository
import com.belongi.mobile.feature.item.domain.usecase.GetItemDetailUseCase
import com.belongi.mobile.feature.item.domain.usecase.ItemCityError
import com.belongi.mobile.feature.item.domain.usecase.ItemDateError
import com.belongi.mobile.feature.item.domain.usecase.ItemDescriptionError
import com.belongi.mobile.feature.item.domain.usecase.ItemLocationError
import com.belongi.mobile.feature.item.domain.usecase.ItemPhoneError
import com.belongi.mobile.feature.item.domain.usecase.ItemTitleError
import com.belongi.mobile.feature.item.domain.usecase.SubmitItemReportOutcome
import com.belongi.mobile.feature.item.domain.usecase.SubmitItemReportUseCase
import com.belongi.mobile.feature.item.domain.usecase.SubmitStage
import com.belongi.mobile.feature.item.domain.usecase.UpdateItemReportUseCase
import com.belongi.mobile.feature.item.domain.usecase.ValidateItemReportInputUseCase
import com.belongi.mobile.feature.item.presentation.toMessageRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class ReportItemViewModel @Inject constructor(
    private val getActiveCategoryTreeUseCase: GetActiveCategoryTreeUseCase,
    private val getItemDetailUseCase: GetItemDetailUseCase,
    private val validateItemReportInputUseCase: ValidateItemReportInputUseCase,
    private val submitItemReportUseCase: SubmitItemReportUseCase,
    private val updateItemReportUseCase: UpdateItemReportUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportItemUiState())
    val uiState: StateFlow<ReportItemUiState> = _uiState.asStateFlow()

    private val _events = Channel<ReportItemEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var initializedMode: ReportFormMode? = null

    fun initialize(mode: ReportFormMode) {
        if (initializedMode == mode) return
        initializedMode = mode

        when (mode) {
            is ReportFormMode.Create -> {
                _uiState.update {
                    it.copy(
                        isEditMode = false,
                        editingItemId = null,
                        itemType = mode.itemType,
                        eventDate = LocalDate.now()
                    )
                }
                loadCategories(forceRefresh = false)
            }

            is ReportFormMode.Edit -> {
                _uiState.update {
                    it.copy(
                        isEditMode = true,
                        editingItemId = mode.itemId,
                        isInitialLoading = true,
                        initialLoadErrorRes = null
                    )
                }
                loadCategories(forceRefresh = false)
                loadExistingItemForEdit(mode.itemId)
            }
        }
    }

    fun retryInitialLoad() {
        val id = _uiState.value.editingItemId ?: return
        loadCategories(forceRefresh = true)
        loadExistingItemForEdit(id)
    }

    fun loadCategories(forceRefresh: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCategoriesLoading = true, isCategoriesError = false) }
            getActiveCategoryTreeUseCase(forceRefresh = forceRefresh).fold(
                onSuccess = { tree ->
                    _uiState.update {
                        it.copy(
                            categories = tree,
                            isCategoriesLoading = false,
                            isCategoriesError = false
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isCategoriesLoading = false,
                            isCategoriesError = true
                        )
                    }
                }
            )
        }
    }

    private fun loadExistingItemForEdit(itemId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isInitialLoading = true, initialLoadErrorRes = null) }
            getItemDetailUseCase(itemId).fold(
                onSuccess = { detail ->
                    val parsedDate = runCatching { LocalDate.parse(detail.eventDate) }
                        .getOrDefault(LocalDate.now())
                    val categoryLabel = if (!detail.parentCategoryName.isNullOrBlank()) {
                        "${detail.parentCategoryName} · ${detail.categoryName}"
                    } else {
                        detail.categoryName
                    }
                    _uiState.update {
                        it.copy(
                            isInitialLoading = false,
                            initialLoadErrorRes = null,
                            itemType = detail.itemType,
                            existingRemotePhotos = detail.images,
                            removedRemoteImageIds = emptyList(),
                            newLocalPhotoUris = emptyList(),
                            title = detail.title,
                            description = detail.description,
                            selectedCategoryId = detail.categoryId,
                            selectedCategoryLabel = categoryLabel,
                            eventDate = parsedDate,
                            locationName = detail.locationName,
                            city = detail.city,
                            contactPhone = detail.contactPhone.orEmpty()
                        )
                    }
                },
                onFailure = { err ->
                    val failure = (err as? ItemDomainException)?.failure ?: ItemFailure.SERVER
                    _uiState.update {
                        it.copy(
                            isInitialLoading = false,
                            initialLoadErrorRes = failure.toMessageRes()
                        )
                    }
                }
            )
        }
    }

    fun onPhotosPicked(uris: List<String>) {
        if (uris.isEmpty()) return
        _uiState.update { state ->
            val available = state.remainingPhotoSlots
            val deduplicated = uris.filter { it !in state.newLocalPhotoUris }.take(available)
            state.copy(
                newLocalPhotoUris = state.newLocalPhotoUris + deduplicated,
                photoErrorRes = if (uris.size > available) R.string.item_error_photo_max_count else null,
                bannerErrorRes = null
            )
        }
    }

    fun onPhotoError(@androidx.annotation.StringRes errorRes: Int) {
        _uiState.update {
            it.copy(
                photoErrorRes = errorRes,
                bannerErrorRes = null
            )
        }
    }

    fun onRemovePhotoSlot(slotId: String) {
        _uiState.update { state ->
            if (slotId.startsWith(REMOTE_SLOT_PREFIX)) {
                val remoteId = slotId.removePrefix(REMOTE_SLOT_PREFIX).toLongOrNull()
                if (remoteId != null) {
                    state.copy(
                        existingRemotePhotos = state.existingRemotePhotos.filterNot { it.id == remoteId },
                        removedRemoteImageIds = state.removedRemoteImageIds + remoteId,
                        photoErrorRes = null
                    )
                } else {
                    state
                }
            } else {
                val localUri = slotId.removePrefix(LOCAL_SLOT_PREFIX)
                state.copy(
                    newLocalPhotoUris = state.newLocalPhotoUris.filterNot { it == localUri },
                    photoErrorRes = null
                )
            }
        }
    }

    fun onTitleChanged(value: String) {
        _uiState.update { it.copy(title = value, titleErrorRes = null, bannerErrorRes = null) }
    }

    fun onDescriptionChanged(value: String) {
        _uiState.update { it.copy(description = value, descriptionErrorRes = null, bannerErrorRes = null) }
    }

    fun onOpenCategorySheet() {
        _uiState.update { it.copy(isCategorySheetOpen = true) }
        if (_uiState.value.categories.isEmpty() && !_uiState.value.isCategoriesLoading) {
            loadCategories(forceRefresh = true)
        }
    }

    fun onDismissCategorySheet() {
        _uiState.update { it.copy(isCategorySheetOpen = false) }
    }

    fun onCategorySelected(id: Long, displayLabel: String) {
        _uiState.update {
            it.copy(
                selectedCategoryId = id,
                selectedCategoryLabel = displayLabel,
                categoryErrorRes = null,
                isCategorySheetOpen = false,
                bannerErrorRes = null
            )
        }
    }

    fun onOpenDatePicker() {
        _uiState.update { it.copy(isDatePickerOpen = true) }
    }

    fun onDismissDatePicker() {
        _uiState.update { it.copy(isDatePickerOpen = false) }
    }

    fun onDateSelected(date: LocalDate) {
        _uiState.update {
            it.copy(
                eventDate = date,
                dateErrorRes = null,
                isDatePickerOpen = false,
                bannerErrorRes = null
            )
        }
    }

    fun onLocationChanged(value: String) {
        _uiState.update { it.copy(locationName = value, locationErrorRes = null, bannerErrorRes = null) }
    }

    fun onCityChanged(value: String) {
        _uiState.update { it.copy(city = value, cityErrorRes = null, bannerErrorRes = null) }
    }

    fun onContactPhoneChanged(value: String) {
        _uiState.update { it.copy(contactPhone = value, phoneErrorRes = null, bannerErrorRes = null) }
    }

    fun onSubmitClicked() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val validation = validateItemReportInputUseCase(
            title = state.title,
            description = state.description,
            categoryId = state.selectedCategoryId,
            locationName = state.locationName,
            city = state.city,
            eventDate = state.eventDate,
            contactPhone = state.contactPhone,
            totalPhotoCount = state.totalPhotoCount
        )

        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    titleErrorRes = when (validation.titleError) {
                        ItemTitleError.REQUIRED -> R.string.item_error_title_required
                        ItemTitleError.TOO_LONG -> R.string.item_error_title_too_long
                        null -> null
                    },
                    descriptionErrorRes = when (validation.descriptionError) {
                        ItemDescriptionError.REQUIRED -> R.string.item_error_description_required
                        ItemDescriptionError.TOO_LONG -> R.string.item_error_description_too_long
                        null -> null
                    },
                    categoryErrorRes = if (validation.isCategoryMissing) {
                        R.string.item_error_category_required
                    } else {
                        null
                    },
                    locationErrorRes = when (validation.locationError) {
                        ItemLocationError.REQUIRED -> R.string.item_error_location_required
                        ItemLocationError.TOO_LONG -> R.string.item_error_location_too_long
                        null -> null
                    },
                    cityErrorRes = when (validation.cityError) {
                        ItemCityError.REQUIRED -> R.string.item_error_city_required
                        ItemCityError.TOO_LONG -> R.string.item_error_city_too_long
                        null -> null
                    },
                    dateErrorRes = when (validation.dateError) {
                        ItemDateError.REQUIRED -> R.string.item_error_date_required
                        ItemDateError.IN_FUTURE -> R.string.item_error_date_future
                        null -> null
                    },
                    phoneErrorRes = when (validation.phoneError) {
                        ItemPhoneError.TOO_LONG -> R.string.item_error_phone_too_long
                        null -> null
                    },
                    photoErrorRes = if (validation.isPhotoCountExceeded) {
                        R.string.item_error_photo_max_count
                    } else {
                        null
                    }
                )
            }
            return
        }

        val categoryId = state.selectedCategoryId ?: return

        if (state.isEditMode && state.editingItemId != null) {
            submitEdit(itemId = state.editingItemId, categoryId = categoryId, state = state)
        } else {
            submitCreate(categoryId = categoryId, state = state)
        }
    }

    private fun submitCreate(categoryId: Long, state: ReportItemUiState) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    submitStage = SubmitStage.SAVING_DETAILS,
                    bannerErrorRes = null,
                    photoErrorRes = null
                )
            }

            val draft = CreateItemDraft(
                categoryId = categoryId,
                title = state.title,
                description = state.description,
                itemType = state.itemType,
                locationName = state.locationName,
                city = state.city,
                eventDate = state.eventDate,
                contactPhone = state.contactPhone.trim().takeIf { it.isNotEmpty() }
            )

            val outcome = submitItemReportUseCase(
                draft = draft,
                localPhotoUris = state.newLocalPhotoUris,
                existingCreatedItem = state.partialCreatedItem,
                onStageChanged = { stage ->
                    _uiState.update { it.copy(submitStage = stage) }
                }
            )

            when (outcome) {
                is SubmitItemReportOutcome.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitStage = null,
                            partialCreatedItem = null,
                            submittedItem = outcome.item
                        )
                    }
                }

                is SubmitItemReportOutcome.PartialPhotoFailure -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitStage = null,
                            partialCreatedItem = outcome.createdItem,
                            bannerErrorRes = R.string.item_error_photo_upload_partial,
                            photoErrorRes = if (outcome.failure.isPhotoSpecific()) {
                                outcome.failure.toMessageRes()
                            } else {
                                null
                            }
                        )
                    }
                }

                is SubmitItemReportOutcome.Failure -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitStage = null,
                            photoErrorRes = if (outcome.failure.isPhotoSpecific()) {
                                outcome.failure.toMessageRes()
                            } else {
                                null
                            },
                            categoryErrorRes = if (outcome.failure == ItemFailure.INACTIVE_CATEGORY) {
                                R.string.item_error_inactive_category
                            } else {
                                it.categoryErrorRes
                            },
                            bannerErrorRes = if (!outcome.failure.isPhotoSpecific()) {
                                outcome.failure.toMessageRes()
                            } else {
                                null
                            }
                        )
                    }
                }
            }
        }
    }

    private fun submitEdit(itemId: Long, categoryId: Long, state: ReportItemUiState) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    submitStage = if (state.newLocalPhotoUris.isNotEmpty()) {
                        SubmitStage.UPLOADING_PHOTOS
                    } else {
                        SubmitStage.SAVING_DETAILS
                    },
                    bannerErrorRes = null,
                    photoErrorRes = null
                )
            }

            val draft = UpdateItemDraft(
                categoryId = categoryId,
                title = state.title,
                description = state.description,
                locationName = state.locationName,
                city = state.city,
                eventDate = state.eventDate,
                contactPhone = state.contactPhone.trim().takeIf { it.isNotEmpty() }
            )

            updateItemReportUseCase(
                itemId = itemId,
                draft = draft,
                keptRemoteImageCount = state.existingRemotePhotos.size,
                removedRemoteImageIds = state.removedRemoteImageIds,
                newLocalPhotoUris = state.newLocalPhotoUris
            ).fold(
                onSuccess = { updated ->
                    _uiState.update { it.copy(isSubmitting = false, submitStage = null) }
                    _events.send(ReportItemEvent.EditCompleted(updated.id))
                },
                onFailure = { err ->
                    val failure = (err as? ItemDomainException)?.failure ?: ItemFailure.SERVER
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitStage = null,
                            photoErrorRes = if (failure.isPhotoSpecific()) failure.toMessageRes() else null,
                            bannerErrorRes = if (!failure.isPhotoSpecific()) failure.toMessageRes() else null
                        )
                    }
                }
            )
        }
    }

    private fun ItemFailure.isPhotoSpecific(): Boolean = when (this) {
        ItemFailure.PHOTO_MAX_COUNT_EXCEEDED,
        ItemFailure.PHOTO_INVALID_FORMAT,
        ItemFailure.PHOTO_TOO_LARGE,
        ItemFailure.PHOTO_READ_FAILED -> true
        else -> false
    }

    companion object {
        const val REMOTE_SLOT_PREFIX = "remote_"
        const val LOCAL_SLOT_PREFIX = "local_"
        val MAX_PHOTOS: Int = ItemRepository.MAX_ITEM_PHOTOS
    }
}
