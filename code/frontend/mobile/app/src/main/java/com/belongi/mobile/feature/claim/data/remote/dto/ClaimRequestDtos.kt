package com.belongi.mobile.feature.claim.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateClaimRequestDto(
    val itemId: Long,
    val lostItemId: Long? = null,
    val description: String,
    val lostLocation: String? = null,
    val lostDate: String? = null,
    val identifyingDetails: String,
    val ownershipProofType: String? = null
)

@Serializable
data class ReviewClaimRequestDto(
    val decision: String,
    val reviewNote: String? = null
)

@Serializable
data class VerifyHandoverRequestDto(
    val handoverCode: String
)
