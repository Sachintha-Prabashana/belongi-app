package com.belongi.mobile.feature.auth.domain.usecase

internal object AuthValidationRules {
    const val MAX_FULL_NAME_LENGTH = 150
    const val MAX_EMAIL_LENGTH = 255
    const val MIN_PASSWORD_LENGTH = 8
    const val MAX_PASSWORD_LENGTH = 72
    const val MAX_PHONE_NUMBER_LENGTH = 20

    // Matches backend UserRegistrationReqDTO @Pattern exactly
    val ASCII_EMAIL_REGEX = Regex("""^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$""")
}
