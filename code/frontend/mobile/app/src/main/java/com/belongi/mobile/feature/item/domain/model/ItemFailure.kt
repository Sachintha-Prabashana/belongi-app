package com.belongi.mobile.feature.item.domain.model

enum class ItemFailure {
    CONFIGURATION,
    NETWORK,
    UNAUTHORIZED,
    FORBIDDEN,
    NOT_FOUND,
    INACTIVE_CATEGORY,
    PHOTO_MAX_COUNT_EXCEEDED,
    PHOTO_INVALID_FORMAT,
    PHOTO_TOO_LARGE,
    PHOTO_READ_FAILED,
    MEDIA_STORAGE,
    INVALID_INPUT,
    SERVER
}

class ItemDomainException(
    val failure: ItemFailure,
    override val message: String? = null
) : Exception(message ?: failure.name)
