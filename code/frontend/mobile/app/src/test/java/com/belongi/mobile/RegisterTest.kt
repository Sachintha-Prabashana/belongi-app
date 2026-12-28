package com.belongi.mobile

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.belongi.mobile.core.network.ApiResponseDto
import com.belongi.mobile.core.session.SessionManager
import com.belongi.mobile.core.session.StoredSessionPayload
import com.belongi.mobile.feature.auth.data.local.EmailPreferences
import com.belongi.mobile.feature.auth.data.remote.AuthApiService
import com.belongi.mobile.feature.auth.data.remote.dto.LoginRequestDto
import com.belongi.mobile.feature.auth.data.remote.dto.LoginResponseDto
import com.belongi.mobile.feature.auth.data.remote.dto.RegisterRequestDto
import com.belongi.mobile.feature.auth.data.remote.dto.RegisterResponseDto
import com.belongi.mobile.feature.auth.data.repository.AuthRepositoryImpl
import com.belongi.mobile.feature.auth.domain.model.AuthSessionStatus
import com.belongi.mobile.feature.auth.domain.model.AuthUser
import com.belongi.mobile.feature.auth.domain.model.ConfirmPasswordValidationError
import com.belongi.mobile.feature.auth.domain.model.FullNameValidationError
import com.belongi.mobile.feature.auth.domain.model.PhoneNumberValidationError
import com.belongi.mobile.feature.auth.domain.model.RegisterEmailValidationError
import com.belongi.mobile.feature.auth.domain.model.RegisterFailure
import com.belongi.mobile.feature.auth.domain.model.RegisterPasswordValidationError
import com.belongi.mobile.feature.auth.domain.repository.AuthRepository
import com.belongi.mobile.feature.auth.domain.repository.RegisterDomainException
import com.belongi.mobile.feature.auth.domain.usecase.RegisterUseCase
import com.belongi.mobile.feature.auth.domain.usecase.ValidateRegistrationInputUseCase
import com.belongi.mobile.feature.auth.presentation.register.RegisterNavigationEvent
import com.belongi.mobile.feature.auth.presentation.register.RegisterViewModel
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
class RegisterTest {

    private val testDispatcher = StandardTestDispatcher()
    private val validateUseCase = ValidateRegistrationInputUseCase()
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // --- 1. ValidateRegistrationInputUseCase tests ---

    @Test
    fun `validateRegistrationInput accepts valid fields matching backend constraints`() {
        val result = validateUseCase(
            fullName = "  Sachin Prabash  ",
            email = "  sachin@belongi.app ",
            password = "Password1",
            confirmPassword = "Password1",
            acceptedTerms = true
        )
        assertTrue(result.isValid)
        assertNull(result.fullNameError)
        assertNull(result.emailError)
        assertNull(result.passwordError)
        assertNull(result.confirmPasswordError)
        assertFalse(result.termsNotAccepted)
    }

    @Test
    fun `validateRegistrationInput catches invalid name, email, password, mismatch, and terms`() {
        val invalid = validateUseCase(
            fullName = "   ",
            email = "testuser@gmail.com,",
            password = "passwordonly",
            confirmPassword = "different",
            acceptedTerms = false
        )
        assertFalse(invalid.isValid)
        assertEquals(FullNameValidationError.REQUIRED, invalid.fullNameError)
        assertEquals(RegisterEmailValidationError.INVALID_FORMAT, invalid.emailError)
        assertEquals(RegisterPasswordValidationError.MISSING_NUMBER, invalid.passwordError)
        assertEquals(ConfirmPasswordValidationError.MISMATCH, invalid.confirmPasswordError)
        assertTrue(invalid.termsNotAccepted)

        assertEquals(
            FullNameValidationError.TOO_LONG,
            validateUseCase("a".repeat(151), "a@b.co", "Passw0rd", "Passw0rd", acceptedTerms = true).fullNameError
        )
        assertEquals(
            RegisterPasswordValidationError.TOO_SHORT,
            validateUseCase("Sachin", "a@b.co", "Pass1", "Pass1", acceptedTerms = true).passwordError
        )
        assertEquals(
            RegisterPasswordValidationError.TOO_LONG,
            validateUseCase("Sachin", "a@b.co", "1" + "a".repeat(72), "1" + "a".repeat(72), acceptedTerms = true).passwordError
        )
        assertEquals(
            ConfirmPasswordValidationError.REQUIRED,
            validateUseCase("Sachin", "a@b.co", "Password1", "  ", acceptedTerms = true).confirmPasswordError
        )
        assertEquals(
            PhoneNumberValidationError.TOO_LONG,
            validateUseCase("Sachin", "a@b.co", "Password1", "Password1", phoneNumber = "0".repeat(21), acceptedTerms = true).phoneNumberError
        )
        assertNull(
            validateUseCase("Sachin", "a@b.co", "Password1", "Password1", phoneNumber = "  ", acceptedTerms = true).phoneNumberError
        )
    }

    // --- 2. DTO serialization + AuthRepositoryImpl.register tests ---

    @Test
    fun `registerRequestDto serializes confirmation_password in snake_case and omits null phoneNumber`() {
        val encoded = json.encodeToString(
            RegisterRequestDto.serializer(),
            RegisterRequestDto(
                fullName = "Sachin Prabash",
                email = "sachin@belongi.app",
                password = "Password1",
                confirmationPassword = "Password1"
            )
        )
        assertTrue(encoded.contains(""""confirmation_password":"Password1""""))
        assertFalse(encoded.contains("phoneNumber"))
    }

    @Test
    fun `repository register handles 201 success, 409 conflict, 400 bad request, IOException, and missing config`() = runTest {
        val sessionManager = SessionManager(FakeDataStore(StoredSessionPayload()))
        val emailPreferences = EmailPreferences(FakeDataStore(emptyPreferences()))

        // 1. Success
        var captured: RegisterRequestDto? = null
        val okRepo = AuthRepositoryImpl(
            authApiService = fakeRegisterApi { req ->
                captured = req
                ApiResponseDto(
                    success = true,
                    data = RegisterResponseDto("Registration successful. Please login to continue.")
                )
            },
            sessionManager = sessionManager,
            emailPreferences = emailPreferences,
            json = json,
            isApiConfigured = true
        )
        assertTrue(okRepo.register("Sachin Prabash", "sachin@belongi.app", "Password1", "Password1", "  +94 77 123 4567  ").isSuccess)
        assertEquals("Sachin Prabash", captured?.fullName)
        assertEquals("Password1", captured?.confirmationPassword)
        assertEquals("+94 77 123 4567", captured?.phoneNumber)

        assertTrue(okRepo.register("Sachin Prabash", "sachin@belongi.app", "Password1", "Password1", "   ").isSuccess)
        assertNull(captured?.phoneNumber)

        // 2. 409 Conflict -> EMAIL_ALREADY_EXISTS
        val conflictRepo = AuthRepositoryImpl(
            authApiService = fakeRegisterApi {
                throw httpError(409, """{"success":false,"data":{"message":"Email is already registered"}}""")
            },
            sessionManager = sessionManager,
            emailPreferences = emailPreferences,
            json = json,
            isApiConfigured = true
        )
        assertFailureReason(
            RegisterFailure.EMAIL_ALREADY_EXISTS,
            conflictRepo.register("Sachin", "sachin@belongi.app", "Password1", "Password1")
        )

        // 3. 400 Bad Request -> INVALID_INPUT
        val badReqRepo = AuthRepositoryImpl(
            authApiService = fakeRegisterApi {
                throw httpError(400, """{"success":false,"data":{"message":"Password mismatch"}}""")
            },
            sessionManager = sessionManager,
            emailPreferences = emailPreferences,
            json = json,
            isApiConfigured = true
        )
        assertFailureReason(
            RegisterFailure.INVALID_INPUT,
            badReqRepo.register("Sachin", "sachin@belongi.app", "Password1", "Password1")
        )

        // 4. IOException -> NETWORK
        val offlineRepo = AuthRepositoryImpl(
            authApiService = fakeRegisterApi { throw IOException("Timeout") },
            sessionManager = sessionManager,
            emailPreferences = emailPreferences,
            json = json,
            isApiConfigured = true
        )
        assertFailureReason(
            RegisterFailure.NETWORK,
            offlineRepo.register("Sachin", "sachin@belongi.app", "Password1", "Password1")
        )

        // 5. Missing config -> CONFIGURATION
        val unconfiguredRepo = AuthRepositoryImpl(
            authApiService = fakeRegisterApi { error("Should not call API") },
            sessionManager = sessionManager,
            emailPreferences = emailPreferences,
            json = json,
            isApiConfigured = false
        )
        assertFailureReason(
            RegisterFailure.CONFIGURATION,
            unconfiguredRepo.register("Sachin", "sachin@belongi.app", "Password1", "Password1")
        )
    }

    // --- 3. RegisterViewModel tests ---

    @Test
    fun `viewModel validates fields, surfaces 409 duplicate email, and emits NavigateToLogin on success`() = runTest {
        val fakeRepo = FakeAuthRepository()
        val viewModel = RegisterViewModel(RegisterUseCase(fakeRepo, validateUseCase))

        // Submit empty form -> validation errors
        viewModel.onCreateAccountClicked()
        advanceUntilIdle()
        assertEquals(R.string.register_error_full_name_required, viewModel.uiState.value.fullNameErrorRes)
        assertEquals(R.string.login_error_email_required, viewModel.uiState.value.emailErrorRes)
        assertEquals(R.string.login_error_password_required, viewModel.uiState.value.passwordErrorRes)
        assertEquals(R.string.register_error_terms_required, viewModel.uiState.value.termsErrorRes)

        // Fill valid details -> duplicate email 409
        fakeRepo.nextRegisterFailure = RegisterFailure.EMAIL_ALREADY_EXISTS
        viewModel.onFullNameChanged("Sachin Prabash")
        viewModel.onEmailChanged("  sachin@belongi.app  ")
        viewModel.onPasswordChanged("Password123")
        viewModel.onConfirmPasswordChanged("Password123")
        viewModel.onAcceptedTermsChanged(true)
        viewModel.onCreateAccountClicked()
        advanceUntilIdle()
        assertEquals(R.string.register_error_email_exists, viewModel.uiState.value.emailErrorRes)
        assertEquals(R.string.register_error_email_exists, viewModel.uiState.value.banner?.messageRes)
        assertEquals(AppBannerVariant.ERROR, viewModel.uiState.value.banner?.variant)

        // Success -> clears password fields and emits NavigateToLogin with trimmed email
        fakeRepo.nextRegisterFailure = null
        viewModel.onCreateAccountClicked()
        advanceUntilIdle()
        assertEquals("", viewModel.uiState.value.password)
        assertEquals("", viewModel.uiState.value.confirmPassword)
        assertNull(viewModel.uiState.value.banner)
        assertEquals(
            RegisterNavigationEvent.NavigateToLogin("sachin@belongi.app"),
            viewModel.events.first()
        )
    }

    private fun assertFailureReason(expected: RegisterFailure, result: Result<Unit>) {
        val ex = result.exceptionOrNull() as? RegisterDomainException
        assertNotNull(ex)
        assertEquals(expected, ex?.failure)
    }

    private fun fakeRegisterApi(
        block: suspend (RegisterRequestDto) -> ApiResponseDto<RegisterResponseDto>
    ): AuthApiService = object : AuthApiService {
        override suspend fun login(request: LoginRequestDto): ApiResponseDto<LoginResponseDto> =
            error("Not used in RegisterTest")

        override suspend fun register(request: RegisterRequestDto): ApiResponseDto<RegisterResponseDto> =
            block(request)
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

    private class FakeAuthRepository : AuthRepository {
        private val statusFlow = MutableStateFlow<AuthSessionStatus>(AuthSessionStatus.Unauthenticated)
        var nextRegisterFailure: RegisterFailure? = null

        override fun observeSessionStatus(): Flow<AuthSessionStatus> = statusFlow
        override suspend fun getRememberedEmail(): String = ""
        override suspend fun clearRememberedEmail() = Unit
        override suspend fun login(email: String, password: String, rememberMe: Boolean): Result<AuthUser> =
            error("Not used in RegisterTest")

        override suspend fun register(
            fullName: String,
            email: String,
            password: String,
            confirmPassword: String,
            phoneNumber: String?
        ): Result<Unit> {
            nextRegisterFailure?.let { return Result.failure(RegisterDomainException(it)) }
            return Result.success(Unit)
        }

        override suspend fun logout() = Unit
    }
}
