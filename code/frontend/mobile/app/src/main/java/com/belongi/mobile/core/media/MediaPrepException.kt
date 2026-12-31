package com.belongi.mobile.core.media

enum class MediaPrepFailure {
    MAX_COUNT_EXCEEDED,
    INVALID_FORMAT,
    TOO_LARGE,
    READ_FAILED
}

class MediaPrepException(
    val failure: MediaPrepFailure
) : Exception(failure.name)
