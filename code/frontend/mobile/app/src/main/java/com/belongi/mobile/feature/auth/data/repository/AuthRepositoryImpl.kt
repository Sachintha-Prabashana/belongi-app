package com.belongi.mobile.feature.auth.data.repository

import android.os.Build
import com.belongi.mobile.core.network.ErrorResponseDto
import com.belongi.mobile.core.session.SessionManager
import com.belongi.mobile.core.session.SessionState
import com.belongi.mobile.feature.auth.data.local.EmailPreferences
import com.belongi.mobile.feature.auth.data.remote.AuthApiService
import com.belongi.mobile.feature.auth.data.remote.dto.LoginRequestDto
import com.belongi.mobile.feature.auth.data.remote.dto.RegisterRequestDto
import com.belongi.mobile.feature.auth.domain.model.AuthSessionStatus
import com.belongi.mobile.feature.auth.domain.model.AuthUser
import com.belongi.mobile.feature.auth.domain.model.LoginFailure
import com.belongi.mobile.feature.auth.domain.model.RegisterFailure
import com.belongi.mobile.feature.auth.domain.repository.AuthRepository
import com.belongi.mobile.feature.auth.domain.repository.LoginDomainException
import com.belongi.mobile.feature.auth.domain.repository.RegisterDomainException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApiService: AuthApiService,
    private val sessionManager: SessionManager,
    private val emailPreferences: EmailPreferences,
    private val json: Json,
    @Named("is_api_configured") private val isApiConfigured: Boolean
) : AuthRepository {

    override fun observeSessionStatus(): Flow<AuthSessionStatus> =
        sessionManager.sessionState.map { state ->
            when (state) {
                SessionState.Loading -> AuthSessionStatus.Loading
                SessionState.Unauthenticated -> AuthSessionStatus.Unauthenticated
                is SessionState.Authenticated -> AuthSessionStatus.Authenticated(state.user)
            }
        }

    override suspend fun getRememberedEmail(): String =
        emailPreferences.getRememberedEmail()

    override suspend fun clearRememberedEmail() {
        emailPreferences.clearRememberedEmail()
    }

    override suspend fun login(
        email: String,
        password: String,
        rememberMe: Boolean
    ): Result<AuthUser> {
        if (!isApiConfigured) {
            return Result.failure(LoginDomainException(LoginFailure.CONFIGURATION))
        }

        return try {
            val response = authApiService.login(
                LoginRequestDto(
                    email = email,
                    password = password,
                    deviceType = DEVICE_TYPE_ANDROID,
                    deviceName = resolveDeviceName()
                )
            )

            val payload = response.data
            if (!response.success || payload == null || payload.accessToken.isBlank()) {
                return Result.failure(LoginDomainException(LoginFailure.SERVER))
            }

            val user = payload.user.toDomain()
            sessionManager.saveSession(
                user = user,
                accessToken = payload.accessToken,
                refreshToken = payload.refreshToken,
                tokenType = payload.tokenType,
                expiresInSeconds = payload.expiresIn
            )

            if (rememberMe) {
                emailPreferences.saveRememberedEmail(email)
            } else {
                emailPreferences.clearRememberedEmail()
            }

            Result.success(user)
        } catch (ce: CancellationException) {
            throw ce
        } catch (http: HttpException) {
            Result.failure(LoginDomainException(mapHttpException(http)))
        } catch (_: SerializationException) {
            Result.failure(LoginDomainException(LoginFailure.SERVER))
        } catch (e: IOException) {
            android.util.Log.e("AUTH_API", "Network error", e)
            Result.failure(LoginDomainException(LoginFailure.NETWORK))
        } catch (_: Exception) {
            Result.failure(LoginDomainException(LoginFailure.SERVER))
        }
    }

    override suspend fun register(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
        phoneNumber: String?
    ): Result<Unit> {
        if (!isApiConfigured) {
            return Result.failure(RegisterDomainException(RegisterFailure.CONFIGURATION))
        }

        return try {
            val response = authApiService.register(
                RegisterRequestDto(
                    fullName = fullName,
                    email = email,
                    password = password,
                    confirmationPassword = confirmPassword,
                    phoneNumber = phoneNumber?.trim()?.ifBlank { null }
                )
            )

            if (!response.success || response.data == null) {
                return Result.failure(RegisterDomainException(RegisterFailure.SERVER))
            }

            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (http: HttpException) {
            val failure = when (http.code()) {
                409 -> RegisterFailure.EMAIL_ALREADY_EXISTS
                400 -> RegisterFailure.INVALID_INPUT
                else -> RegisterFailure.SERVER
            }
            Result.failure(RegisterDomainException(failure))
        } catch (_: SerializationException) {
            Result.failure(RegisterDomainException(RegisterFailure.SERVER))
        } catch (e: IOException) {
            android.util.Log.e("AUTH_API", "Register network error", e)
            Result.failure(RegisterDomainException(RegisterFailure.NETWORK))
        } catch (_: Exception) {
            Result.failure(RegisterDomainException(RegisterFailure.SERVER))
        }
    }

    override suspend fun logout() {
        sessionManager.clearSession()
    }

    private fun mapHttpException(exception: HttpException): LoginFailure {
        if (exception.code() == 401) {
            val rawBody = runCatching { exception.response()?.errorBody()?.string() }.getOrNull()
            val message = rawBody?.let {
                runCatching { json.decodeFromString(ErrorResponseDto.serializer(), it) }
                    .getOrNull()?.data?.message
            }.orEmpty()

            return if (message.contains("not active", ignoreCase = true)) {
                LoginFailure.ACCOUNT_INACTIVE
            } else {
                LoginFailure.INVALID_CREDENTIALS
            }
        }
        return if (exception.code() in 400..499) {
            LoginFailure.INVALID_CREDENTIALS
        } else {
            LoginFailure.SERVER
        }
    }

    private fun resolveDeviceName(): String? {
        val manufacturer = Build.MANUFACTURER.orEmpty().trim()
        val model = Build.MODEL.orEmpty().trim()
        val combined = if (model.startsWith(manufacturer, ignoreCase = true)) {
            model
        } else {
            "$manufacturer $model".trim()
        }
        return combined.takeIf { it.isNotEmpty() }?.take(MAX_DEVICE_NAME_LENGTH)
    }

    private companion object {
        const val DEVICE_TYPE_ANDROID = "ANDROID"
        const val MAX_DEVICE_NAME_LENGTH = 150
    }
}
