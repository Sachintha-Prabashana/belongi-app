package com.belongi.mobile.navigation

import kotlinx.serialization.Serializable

@Serializable
data class LoginDest(
    val prefillEmail: String? = null,
    val showRegisteredBanner: Boolean = false
)

@Serializable
data object RegisterDest

@Serializable
data object ForgotPasswordDest

@Serializable
data object HomeDest

@Serializable
data object AdminDest

@Serializable
data class ReportItemDest(
    val itemType: String
)

@Serializable
data class EditItemDest(
    val itemId: Long
)

@Serializable
data class ItemDetailDest(
    val itemId: Long
)

@Serializable
data class ExploreDest(
    val initialType: String? = null,
    val initialCategoryId: Long? = null,
    val initialCity: String? = null,
    val initialQuery: String? = null
)

@Serializable
data class SubmitClaimDest(
    val itemId: Long,
    val itemTitle: String,
    val itemCity: String
)

@Serializable
data class ItemClaimsDest(
    val itemId: Long,
    val itemTitle: String
)

@Serializable
data class ClaimDetailDest(
    val claimId: Long
)
