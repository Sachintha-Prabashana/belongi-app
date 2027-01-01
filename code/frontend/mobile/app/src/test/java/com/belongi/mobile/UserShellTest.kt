package com.belongi.mobile

import com.belongi.mobile.feature.auth.domain.model.AuthSessionStatus
import com.belongi.mobile.feature.auth.domain.model.AuthUser
import com.belongi.mobile.feature.auth.domain.repository.AuthRepository
import com.belongi.mobile.feature.auth.domain.usecase.LogoutUseCase
import com.belongi.mobile.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import com.belongi.mobile.feature.user.presentation.navigation.UserDestination
import com.belongi.mobile.feature.user.presentation.shell.ReportIntentType
import com.belongi.mobile.feature.user.presentation.shell.ReportsTabSegment
import com.belongi.mobile.feature.user.presentation.shell.UserShellEvent
import com.belongi.mobile.feature.user.presentation.shell.UserShellViewModel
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UserShellTest {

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
    fun `userDestination splits leading and trailing slots around center FAB`() {
        assertEquals(listOf(UserDestination.HOME, UserDestination.REPORTS), UserDestination.leadingTabs)
        assertEquals(listOf(UserDestination.CHAT, UserDestination.PROFILE), UserDestination.trailingTabs)
        assertEquals(UserDestination.REPORTS, UserDestination.fromRouteKey("user_reports"))
    }

    @Test
    fun `userShellViewModel derives firstName and initials, switches tabs, handles report sheet, and signs out`() = runTest {
        val fakeRepo = FakeUserAuthRepository(
            AuthSessionStatus.Authenticated(
                AuthUser(
                    id = 7L,
                    fullName = "Sachin Prabash",
                    email = "sachin@belongi.app",
                    role = "USER"
                )
            )
        )
        val viewModel = UserShellViewModel(
            observeAuthSessionUseCase = ObserveAuthSessionUseCase(fakeRepo),
            logoutUseCase = LogoutUseCase(fakeRepo)
        )

        advanceUntilIdle()
        assertEquals(UserDestination.HOME, viewModel.uiState.value.selectedDestination)
        assertEquals("Sachin", viewModel.uiState.value.userFirstName)
        assertEquals("Sachin Prabash", viewModel.uiState.value.userFullName)
        assertEquals("sachin@belongi.app", viewModel.uiState.value.userEmail)
        assertEquals("SP", viewModel.uiState.value.userInitials)
        assertFalse(viewModel.uiState.value.isAdmin)

        // Open & dismiss center '+' Report Type Bottom Sheet
        viewModel.onOpenReportSheet()
        assertTrue(viewModel.uiState.value.isReportSheetVisible)
        viewModel.onDismissReportSheet()
        assertFalse(viewModel.uiState.value.isReportSheetVisible)

        // Choose "Report lost" -> closes sheet and emits StartReport(LOST)
        viewModel.onOpenReportSheet()
        viewModel.onReportTypeSelected(ReportIntentType.LOST)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isReportSheetVisible)
        assertEquals(UserShellEvent.StartReport(ReportIntentType.LOST), viewModel.events.first())

        // Switching tabs & activity segments keeps destination in sync
        viewModel.onDestinationSelected(UserDestination.REPORTS)
        assertEquals(UserDestination.REPORTS, viewModel.uiState.value.selectedDestination)
        assertEquals(ReportsTabSegment.MY_REPORTS, viewModel.uiState.value.selectedReportsSegment)
        viewModel.onReportsSegmentSelected(ReportsTabSegment.MY_CLAIMS)
        assertEquals(ReportsTabSegment.MY_CLAIMS, viewModel.uiState.value.selectedReportsSegment)

        viewModel.onDestinationSelected(UserDestination.PROFILE)
        assertEquals(UserDestination.PROFILE, viewModel.uiState.value.selectedDestination)

        // Sign out
        viewModel.onSignOutClicked()
        advanceUntilIdle()
        assertTrue(fakeRepo.loggedOut)
        assertEquals(UserShellEvent.SignedOut, viewModel.events.first())
    }

    @Test
    fun `admin user in user view emits ShowInfoMessage instead of opening report sheet`() = runTest {
        val fakeRepo = FakeUserAuthRepository(
            AuthSessionStatus.Authenticated(
                AuthUser(
                    id = 1L,
                    fullName = "Belongi Admin",
                    email = "admin@belongi.com",
                    role = "ADMIN"
                )
            )
        )
        val viewModel = UserShellViewModel(
            observeAuthSessionUseCase = ObserveAuthSessionUseCase(fakeRepo),
            logoutUseCase = LogoutUseCase(fakeRepo)
        )
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isAdmin)
        viewModel.onOpenReportSheet()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isReportSheetVisible)
        assertEquals(
            UserShellEvent.ShowInfoMessage(R.string.item_error_admin_cannot_report),
            viewModel.events.first()
        )
    }

    private class FakeUserAuthRepository(initial: AuthSessionStatus) : AuthRepository {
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
