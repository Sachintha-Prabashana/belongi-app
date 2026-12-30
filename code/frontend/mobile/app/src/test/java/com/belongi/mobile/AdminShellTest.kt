package com.belongi.mobile

import com.belongi.mobile.feature.admin.domain.usecase.GetAdminOverviewUseCase
import com.belongi.mobile.feature.admin.presentation.navigation.AdminDestination
import com.belongi.mobile.feature.admin.presentation.overview.toUiModel
import com.belongi.mobile.feature.admin.presentation.shell.AdminShellEvent
import com.belongi.mobile.feature.admin.presentation.shell.AdminShellViewModel
import com.belongi.mobile.feature.auth.domain.model.AuthSessionStatus
import com.belongi.mobile.feature.auth.domain.model.AuthUser
import com.belongi.mobile.feature.auth.domain.model.UserRole
import com.belongi.mobile.feature.auth.domain.repository.AuthRepository
import com.belongi.mobile.feature.auth.domain.usecase.LogoutUseCase
import com.belongi.mobile.feature.auth.domain.usecase.ObserveAuthSessionUseCase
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
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminShellTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `userRole parsing and authUser initials work for admin and regular users`() {
        val admin = AuthUser(id = 1L, fullName = "Belongi Admin", email = "admin@belongi.com", role = "ADMIN")
        assertTrue(admin.isAdmin)
        assertEquals(UserRole.ADMIN, admin.userRole)
        assertEquals("BA", admin.initials)

        val user = AuthUser(id = 2L, fullName = "Sachin", email = "s@belongi.app", role = "USER")
        assertFalse(user.isAdmin)
        assertEquals(UserRole.USER, user.userRole)
        assertEquals("S", user.initials)
    }

    @Test
    fun `getAdminOverviewUseCase returns complete demo snapshot and maps to UI model`() {
        val summary = GetAdminOverviewUseCase()()
        val uiModel = summary.toUiModel()

        assertEquals(4, uiModel.kpis.size)
        assertEquals(7, uiModel.weeklyBars.size)
        assertEquals(2, uiModel.attentionItems.size)
    }

    @Test
    fun `adminShellViewModel observes admin session, switches tabs and drawer destinations, and signs out`() = runTest {
        val fakeRepo = FakeAdminAuthRepository(
            AuthSessionStatus.Authenticated(
                AuthUser(id = 1L, fullName = "Belongi Admin", email = "admin@belongi.com", role = "ADMIN")
            )
        )
        val viewModel = AdminShellViewModel(
            observeAuthSessionUseCase = ObserveAuthSessionUseCase(fakeRepo),
            getAdminOverviewUseCase = GetAdminOverviewUseCase(),
            logoutUseCase = LogoutUseCase(fakeRepo)
        )

        advanceUntilIdle()
        assertEquals(AdminDestination.OVERVIEW, viewModel.uiState.value.selectedDestination)
        assertEquals("Belongi Admin", viewModel.uiState.value.adminFullName)
        assertEquals("admin@belongi.com", viewModel.uiState.value.adminEmail)
        assertEquals("BA", viewModel.uiState.value.adminInitials)

        viewModel.onDestinationSelected(AdminDestination.CATEGORIES)
        assertEquals(AdminDestination.CATEGORIES, viewModel.uiState.value.selectedDestination)

        viewModel.onDestinationSelected(AdminDestination.USERS)
        assertEquals(AdminDestination.USERS, viewModel.uiState.value.selectedDestination)

        viewModel.onSignOutClicked()
        advanceUntilIdle()
        assertTrue(fakeRepo.loggedOut)
        assertEquals(AdminShellEvent.SignedOut, viewModel.events.first())
    }

    private class FakeAdminAuthRepository(initial: AuthSessionStatus) : AuthRepository {
        private val statusFlow = MutableStateFlow(initial)
        var loggedOut = false

        override fun observeSessionStatus(): Flow<AuthSessionStatus> = statusFlow
        override suspend fun getRememberedEmail(): String = ""
        override suspend fun clearRememberedEmail() = Unit
        override suspend fun login(email: String, password: String, rememberMe: Boolean): Result<AuthUser> =
            error("Unused")
        override suspend fun register(
            fullName: String,
            email: String,
            password: String,
            confirmPassword: String,
            phoneNumber: String?
        ): Result<Unit> = error("Unused")

        override suspend fun logout() {
            loggedOut = true
            statusFlow.value = AuthSessionStatus.Unauthenticated
        }
    }
}
