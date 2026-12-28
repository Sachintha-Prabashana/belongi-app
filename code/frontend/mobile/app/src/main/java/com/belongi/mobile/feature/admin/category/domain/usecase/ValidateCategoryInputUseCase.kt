package com.belongi.mobile.feature.admin.category.domain.usecase

import com.belongi.mobile.feature.admin.category.domain.model.CategoryDescriptionError
import com.belongi.mobile.feature.admin.category.domain.model.CategoryNameError
import com.belongi.mobile.feature.admin.category.domain.model.CategoryValidationResult
import javax.inject.Inject

class ValidateCategoryInputUseCase @Inject constructor() {

    operator fun invoke(
        name: String,
        description: String
    ): CategoryValidationResult {
        val trimmedName = name.trim()
        val nameError = when {
            trimmedName.isEmpty() -> CategoryNameError.REQUIRED
            trimmedName.length > MAX_NAME_LENGTH -> CategoryNameError.TOO_LONG
            else -> null
        }

        val trimmedDescription = description.trim()
        val descriptionError = if (trimmedDescription.length > MAX_DESCRIPTION_LENGTH) {
            CategoryDescriptionError.TOO_LONG
        } else {
            null
        }

        return CategoryValidationResult(
            nameError = nameError,
            descriptionError = descriptionError
        )
    }

    companion object {
        const val MAX_NAME_LENGTH = 100
        const val MAX_DESCRIPTION_LENGTH = 1000
    }
}
