package com.belongi.mobile.core.network

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponseDto<T>(
    val success: Boolean,
    val data: T? = null,
    val timestamp: String? = null
)

@Serializable
data class ErrorResponseDto(
    val success: Boolean = false,
    val data: ErrorDataDto? = null,
    val timestamp: String? = null
) {
    @Serializable
    data class ErrorDataDto(
        val message: String? = null,
        val exception: String? = null
    )
}
