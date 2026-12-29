package com.belongi.mobile.feature.auth.domain.model

enum class UserRole {
    USER,
    ADMIN;

    companion object {
        fun fromRaw(value: String?): UserRole =
            entries.firstOrNull { it.name.equals(value?.trim(), ignoreCase = true) } ?: USER
    }
}

data class AuthUser(
    val id: Long,
    val fullName: String,
    val email: String,
    val profileImageUrl: String? = null,
    val role: String = UserRole.USER.name,
    val accountStatus: String = "ACTIVE",
    val emailVerified: Boolean = false
) {
    val userRole: UserRole
        get() = UserRole.fromRaw(role)

    val isAdmin: Boolean
        get() = userRole == UserRole.ADMIN

    val firstName: String
        get() = fullName.trim().split(Regex("\\s+")).firstOrNull().orEmpty()

    val initials: String
        get() = fullName
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "U" }
}
