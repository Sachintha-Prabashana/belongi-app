package com.belongi.mobile.feature.auth.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequestDto(
    val fullName: String,
    val email: String,
    val password: String,
    @SerialName("confirmation_password")
    val confirmationPassword: String,
    val phoneNumber: String? = null
)
