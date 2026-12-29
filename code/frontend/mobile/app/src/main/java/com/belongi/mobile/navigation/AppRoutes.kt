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
