package com.belongi.mobile.core.network

import kotlinx.serialization.Serializable

@Serializable
data class PagedResponseDto<T>(
    val content: List<T> = emptyList(),
    val page: Int = 0,
    val size: Int = 10,
    val totalElements: Long = 0L,
    val totalPages: Int = 0,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false
)
