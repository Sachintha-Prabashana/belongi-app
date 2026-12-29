package com.belongi.mobile

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.belongi.mobile.core.network.ApiResponseDto
import com.belongi.mobile.core.session.SessionManager
import com.belongi.mobile.core.session.SessionState
import com.belongi.mobile.core.session.StoredSessionPayload
import com.belongi.mobile.feature.auth.data.local.EmailPreferences
import com.belongi.mobile.feature.auth.data.remote.AuthApiService
import com.belongi.mobile.feature.auth.data.remote.dto.LoginRequestDto
import com.belongi.mobile.feature.auth.data.remote.dto.LoginResponseDto
import com.belongi.mobile.feature.auth.data.remote.dto.LoginUserDetailsDto
import com.belongi.mobile.feature.auth.data.remote.dto.RegisterRequestDto
import com.belongi.mobile.feature.auth.data.remote.dto.RegisterResponseDto
import com.belongi.mobile.feature.auth.data.repository.AuthRepositoryImpl
import com.belongi.mobile.feature.auth.domain.model.AuthSessionStatus
import com.belongi.mobile.feature.auth.domain.model.AuthUser
import com.belongi.mobile.feature.auth.domain.model.EmailValidationError
import com.belongi.mobile.feature.auth.domain.model.LoginFailure
import com.belongi.mobile.feature.auth.domain.model.LoginResult
import com.belongi.mobile.feature.auth.domain.model.PasswordValidationError
import com.belongi.mobile.feature.auth.domain.repository.AuthRepository
import com.belongi.mobile.feature.auth.domain.repository.LoginDomainException
import com.belongi.mobile.feature.auth.domain.usecase.GetRememberedEmailUseCase
import com.belongi.mobile.feature.auth.domain.usecase.LoginUseCase
import com.belongi.mobile.feature.auth.domain.usecase.ValidateLoginInputUseCase
import com.belongi.mobile.feature.auth.presentation.login.LoginNavigationEvent
import com.belongi.mobile.feature.auth.presentation.login.LoginViewModel
import com.belongi.mobile.ui.components.AppBannerVariant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class LoginTest {

    private val testDispatcher = StandardTestDispatcher()
    private val validateUseCase = ValidateLoginInputUseCase()
    private val json = Json { ignoreUnknownKeys = true }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // --- 1. ValidateLoginInputUseCase tests ---

    @Test
    fun `validateLoginInput accepts valid email and 8 to 72 char password`() {
        val minValid = validateUseCase("  sachin@belongi.app ", "12345678")
        assertTrue(minValid.isValid)
        assertNull(minValid.emailError)
        assertNull(minValid.passwordError)

        val maxValid = validateUseCase("user@example.com", "a".repeat(72))
        assertTrue(maxValid.isValid)
    }

    @Test
    fun `validateLoginInput flags blank and invalid email formats`() {
        assertEquals(EmailValidationError.REQUIRED, validateUseCase("   ", "password123").emailError)
        assertEquals(EmailValidationError.INVALID_FORMAT, validateUseCase("not-an-email", "password123").emailError)
        assertEquals(EmailValidationError.INVALID_FORMAT, validateUseCase("user@bad", "password123").emailError)
    }

    @Test
    fun `validateLoginInput flags blank, short, and overly long passwords`() {
        assertEquals(PasswordValidationError.REQUIRED, validateUseCase("user@belongi.app", "   ").passwordError)
        assertEquals(PasswordValidationError.TOO_SHORT, validateUseCase("user@belongi.app", "1234567").passwordError)
        assertEquals(PasswordValidationError.TOO_LONG, validateUseCase("user@belongi.app", "a".repeat(73)).passwordError)
    }

    // --- 2. AuthRepositoryImpl tests ---

    @Test
    fun `repository login saves session and remembers email when rememberMe is true`() = runTest {
        val sessionStore = FakeDataStore(StoredSessionPayload())
        val prefsStore = FakeDataStore<Preferences>(emptyPreferences())
        val sessionManager = SessionManager(sessionStore)
        val emailPreferences = EmailPreferences(prefsStore)
        var capturedRequest: LoginRequestDto? = null

        val api = object : AuthApiService {
            override suspend fun login(request: LoginRequestDto): ApiResponseDto<LoginResponseDto> {
                capturedRequest = request
                return ApiResponseDto(
                    success = true,
                    data = LoginResponseDto(
                        user = LoginUserDetailsDto(
                            userId = 7L,
                            fullName = "Sachin Prabash",
                            email = request.email,
                            emailVerified = true
                        ),
                        accessToken = "access-jwt-token",
                        refreshToken = "refresh-token-xyz",
                        tokenType = "Bearer",
                        expiresIn = 900L
                    )
                )
            }

            override suspend fun register(request: RegisterRequestDto): ApiResponseDto<RegisterResponseDto> =
                error("Not used in LoginTest")
        }

        val repo = AuthRepositoryImpl(api, sessionManager, emailPreferences, json, isApiConfigured = true)
        val result = repo.login("sachin@belongi.app", "Passw0rd!", rememberMe = true)

        assertTrue(result.isSuccess)
        assertEquals("ANDROID", capturedRequest?.deviceType)
        assertEquals("access-jwt-token", sessionManager.currentAccessToken())
        assertTrue(sessionManager.sessionState.value is SessionState.Authenticated)
        assertEquals("sachin@belongi.app", repo.getRememberedEmail())

        repo.logout()
        assertNull(sessionManager.currentAccessToken())
        assertEquals(SessionState.Unauthenticated, sessionManager.sessionState.value)
        // Logging out preserves remembered email
        assertEquals("sachin@belongi.app", repo.getRememberedEmail())
    }

    @Test
    fun `repository login maps 401 inactive, 401 bad credentials, IOException, and missing config`() = runTest {
        val sessionManager = SessionManager(FakeDataStore(StoredSessionPayload()))
        val emailPreferences = EmailPreferences(FakeDataStore(emptyPreferences()))

        // 1. Missing API configuration
        val unconfiguredRepo = AuthRepositoryImpl(
            authApiService = fakeApi { error("Should not call API") },
            sessionManager = sessionManager,
            emailPreferences = emailPreferences,
            json = json,
            isApiConfigured = false
        )
        assertFailureReason(LoginFailure.CONFIGURATION, unconfiguredRepo.login("a@b.co", "12345678", false))

        // 2. 401 Invalid credentials
        val badCredsRepo = AuthRepositoryImpl(
            authApiService = fakeApi {
                throw httpError(401, """{"success":false,"data":{"message":"Invalid email or password"}}""")
            },
            sessionManager = sessionManager,
            emailPreferences = emailPreferences,
            json = json,
            isApiConfigured = true
        )
        assertFailureReason(LoginFailure.INVALID_CREDENTIALS, badCredsRepo.login("a@b.co", "12345678", false))

        // 3. 401 Inactive account
        val inactiveRepo = AuthRepositoryImpl(
            authApiService = fakeApi {
                throw httpError(401, """{"success":false,"data":{"message":"Your account is not active"}}""")
            },
            sessionManager = sessionManager,
            emailPreferences = emailPreferences,
            json = json,
            isApiConfigured = true
        )
        assertFailureReason(LoginFailure.ACCOUNT_INACTIVE, inactiveRepo.login("a@b.co", "12345678", false))

        // 4. Network error
        val offlineRepo = AuthRepositoryImpl(
            authApiService = fakeApi { throw IOException("Connection refused") },
            sessionManager = sessionManager,
            emailPreferences = emailPreferences,
            json = json,
            isApiConfigured = true
        )
        assertFailureReason(LoginFailure.NETWORK, offlineRepo.login("a@b.co", "12345678", false))
    }

    // --- 3. LoginViewModel & LoginUseCase tests ---

    @Test
    fun `viewModel preloads remembered email, validates input, and emits NavigateToHome on success`() = runTest {
        val fakeRepo = FakeAuthRepository(initialRememberedEmail = "sachin@belongi.app")
        val viewModel = LoginViewModel(
            loginUseCase = LoginUseCase(fakeRepo, validateUseCase),
            getRememberedEmailUseCase = GetRememberedEmailUseCase(fakeRepo)
        )

        advanceUntilIdle()
        assertEquals("sachin@belongi.app", viewModel.uiState.value.email)
        assertTrue(viewModel.uiState.value.rememberMe)

        // Validation failure (too short password)
        viewModel.onPasswordChanged("short")
        viewModel.onSignInClicked()
        advanceUntilIdle()
        assertEquals(R.string.login_error_password_too_short, viewModel.uiState.value.passwordErrorRes)
        assertFalse(viewModel.uiState.value.isLoading)

        // API failure banner
        fakeRepo.nextFailure = LoginFailure.INVALID_CREDENTIALS
        viewModel.onPasswordChanged("ValidPass123")
        viewModel.onSignInClicked()
        advanceUntilIdle()
        assertEquals(R.string.login_error_invalid_credentials, viewModel.uiState.value.banner?.messageRes)
        assertEquals(AppBannerVariant.ERROR, viewModel.uiState.value.banner?.variant)

        // Success -> clears password from UI state and emits NavigateToHome
        fakeRepo.nextFailure = null
        viewModel.onSignInClicked()
        advanceUntilIdle()
        assertEquals("", viewModel.uiState.value.password)
        assertNull(viewModel.uiState.value.banner)
        assertEquals(LoginNavigationEvent.NavigateToHome, viewModel.events.first())
    }

    private fun assertFailureReason(expected: LoginFailure, result: Result<AuthUser>) {
        val ex = result.exceptionOrNull() as? LoginDomainException
        assertNotNull(ex)
        assertEquals(expected, ex?.failure)
    }

    private fun fakeApi(
        block: suspend (LoginRequestDto) -> ApiResponseDto<LoginResponseDto>
    ): AuthApiService = object : AuthApiService {
        override suspend fun login(request: LoginRequestDto): ApiResponseDto<LoginResponseDto> =
            block(request)

        override suspend fun register(request: RegisterRequestDto): ApiResponseDto<RegisterResponseDto> =
            error("Not used in LoginTest")
    }

    private fun httpError(code: Int, jsonBody: String): HttpException {
        val body = jsonBody.toResponseBody("application/json".toMediaType())
        return HttpException(Response.error<Any>(code, body))
    }

    private class FakeDataStore<T>(initial: T) : DataStore<T> {
        private val state = MutableStateFlow(initial)
        override val data: Flow<T> = state
        override suspend fun updateData(transform: suspend (t: T) -> T): T {
            val next = transform(state.value)
            state.value = next
            return next
        }
    }

    private class FakeAuthRepository(
        initialRememberedEmail: String = ""
    ) : AuthRepository {
        private var remembered = initialRememberedEmail
        private val statusFlow = MutableStateFlow<AuthSessionStatus>(AuthSessionStatus.Unauthenticated)
        var nextFailure: LoginFailure? = null

        override fun observeSessionStatus(): Flow<AuthSessionStatus> = statusFlow
        override suspend fun getRememberedEmail(): String = remembered
        override suspend fun clearRememberedEmail() {
            remembered = ""
        }

        override suspend fun login(email: String, password: String, rememberMe: Boolean): Result<AuthUser> {
            nextFailure?.let { return Result.failure(LoginDomainException(it)) }
            remembered = if (rememberMe) email else ""
            return Result.success(AuthUser(id = 1L, fullName = "Sachin Prabash", email = email))
        }

        override suspend fun register(
            fullName: String,
            email: String,
            password: String,
            confirmPassword: String,
            phoneNumber: String?
        ): Result<Unit> = Result.success(Unit)

        override suspend fun logout() = Unit
    }
}
