package com.belongi.mobile.feature.item.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateItemRequestDto(
    val categoryId: Long,
    val title: String,
    val description: String,
    val itemType: String,
    val locationName: String,
    val city: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val eventDate: String,
    val contactPhone: String? = null
)

@Serializable
data class UpdateItemRequestDto(
    val categoryId: Long,
    val title: String,
    val description: String,
    val locationName: String,
    val city: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val eventDate: String,
    val contactPhone: String? = null
)

@Serializable
data class UpdateItemStatusRequestDto(
    val status: String
)
