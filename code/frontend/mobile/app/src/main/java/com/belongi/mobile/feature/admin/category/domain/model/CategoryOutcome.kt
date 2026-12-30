package com.belongi.mobile.feature.admin.category.domain.model

enum class CategoryNameError {
    REQUIRED,
    TOO_LONG
}

enum class CategoryDescriptionError {
    TOO_LONG
}

enum class CategoryFailure {
    DUPLICATE_NAME,
    DELETE_BLOCKED,
    HAS_ACTIVE_CHILDREN,
    INACTIVE_PARENT,
    CIRCULAR_HIERARCHY,
    INVALID_INPUT,
    UNAUTHORIZED,
    FORBIDDEN,
    NOT_FOUND,
    NETWORK,
    SERVER,
    CONFIGURATION
}

data class CategoryValidationResult(
    val nameError: CategoryNameError? = null,
    val descriptionError: CategoryDescriptionError? = null
) {
    val isValid: Boolean
        get() = nameError == null && descriptionError == null
}
