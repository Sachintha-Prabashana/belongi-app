package com.belongi.mobile.feature.item.domain.usecase

import java.time.LocalDate
import javax.inject.Inject

enum class ItemTitleError {
    REQUIRED,
    TOO_LONG
}

enum class ItemDescriptionError {
    REQUIRED,
    TOO_LONG
}

enum class ItemLocationError {
    REQUIRED,
    TOO_LONG
}

enum class ItemCityError {
    REQUIRED,
    TOO_LONG
}

enum class ItemDateError {
    REQUIRED,
    IN_FUTURE
}

enum class ItemPhoneError {
    TOO_LONG
}

data class ItemReportValidationResult(
    val titleError: ItemTitleError? = null,
    val descriptionError: ItemDescriptionError? = null,
    val isCategoryMissing: Boolean = false,
    val locationError: ItemLocationError? = null,
    val cityError: ItemCityError? = null,
    val dateError: ItemDateError? = null,
    val phoneError: ItemPhoneError? = null,
    val isPhotoCountExceeded: Boolean = false
) {
    val isValid: Boolean
        get() = titleError == null &&
            descriptionError == null &&
            !isCategoryMissing &&
            locationError == null &&
            cityError == null &&
            dateError == null &&
            phoneError == null &&
            !isPhotoCountExceeded
}

class ValidateItemReportInputUseCase @Inject constructor() {

    operator fun invoke(
        title: String,
        description: String,
        categoryId: Long?,
        locationName: String,
        city: String,
        eventDate: LocalDate?,
        contactPhone: String,
        totalPhotoCount: Int,
        today: LocalDate = LocalDate.now()
    ): ItemReportValidationResult {
        val trimmedTitle = title.trim()
        val trimmedDesc = description.trim()
        val trimmedLocation = locationName.trim()
        val trimmedCity = city.trim()
        val trimmedPhone = contactPhone.trim()

        val titleError = when {
            trimmedTitle.isEmpty() -> ItemTitleError.REQUIRED
            trimmedTitle.length > MAX_TITLE_LENGTH -> ItemTitleError.TOO_LONG
            else -> null
        }

        val descriptionError = when {
            trimmedDesc.isEmpty() -> ItemDescriptionError.REQUIRED
            trimmedDesc.length > MAX_DESCRIPTION_LENGTH -> ItemDescriptionError.TOO_LONG
            else -> null
        }

        val locationError = when {
            trimmedLocation.isEmpty() -> ItemLocationError.REQUIRED
            trimmedLocation.length > MAX_LOCATION_LENGTH -> ItemLocationError.TOO_LONG
            else -> null
        }

        val cityError = when {
            trimmedCity.isEmpty() -> ItemCityError.REQUIRED
            trimmedCity.length > MAX_CITY_LENGTH -> ItemCityError.TOO_LONG
            else -> null
        }

        val dateError = when {
            eventDate == null -> ItemDateError.REQUIRED
            eventDate.isAfter(today) -> ItemDateError.IN_FUTURE
            else -> null
        }

        val phoneError = if (trimmedPhone.length > MAX_PHONE_LENGTH) {
            ItemPhoneError.TOO_LONG
        } else {
            null
        }

        return ItemReportValidationResult(
            titleError = titleError,
            descriptionError = descriptionError,
            isCategoryMissing = categoryId == null || categoryId <= 0L,
            locationError = locationError,
            cityError = cityError,
            dateError = dateError,
            phoneError = phoneError,
            isPhotoCountExceeded = totalPhotoCount > MAX_PHOTOS
        )
    }

    companion object {
        const val MAX_TITLE_LENGTH = 150
        const val MAX_DESCRIPTION_LENGTH = 2000
        const val MAX_LOCATION_LENGTH = 200
        const val MAX_CITY_LENGTH = 100
        const val MAX_PHONE_LENGTH = 20
        const val MAX_PHOTOS = 4
    }
}
