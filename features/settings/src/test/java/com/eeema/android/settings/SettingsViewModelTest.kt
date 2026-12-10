package com.eeema.android.settings

import com.eeema.android.domain.model.User
import com.eeema.android.domain.repository.AuthenticationRepository
import com.eeema.android.domain.usecases.LogoutUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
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
class SettingsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `starts idle`() {
        val viewModel = SettingsViewModel(LogoutUseCase(FakeAuthenticationRepository()))

        assertEquals(SettingsUiState(), viewModel.state.value)
    }

    @Test
    fun `logs out and stops loading`() = runTest(dispatcher) {
        val viewModel = SettingsViewModel(LogoutUseCase(FakeAuthenticationRepository()))

        viewModel.onLogout()
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(null, viewModel.state.value.effect)
    }

    @Test
    fun `shows an error when logout fails`() = runTest(dispatcher) {
        val repository = FakeAuthenticationRepository(
            logoutResult = Result.failure(IllegalStateException("boom")),
        )
        val viewModel = SettingsViewModel(LogoutUseCase(repository))

        viewModel.onLogout()
        advanceUntilIdle()

        val effect = viewModel.state.value.effect
        assertTrue(effect is SettingsUiEffect.ShowError)
        assertEquals(
            R.string.settings_logout_error,
            (effect as SettingsUiEffect.ShowError).messageRes,
        )
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `ignores repeated logout while loading`() = runTest(dispatcher) {
        val repository = FakeAuthenticationRepository()
        val viewModel = SettingsViewModel(LogoutUseCase(repository))

        viewModel.onLogout()
        viewModel.onLogout()
        advanceUntilIdle()

        assertEquals(1, repository.logoutCalls)
    }

    @Test
    fun `clears the error effect once consumed`() = runTest(dispatcher) {
        val repository = FakeAuthenticationRepository(
            logoutResult = Result.failure(IllegalStateException("boom")),
        )
        val viewModel = SettingsViewModel(LogoutUseCase(repository))

        viewModel.onLogout()
        advanceUntilIdle()
        viewModel.onConsumeEffect()

        assertEquals(null, viewModel.state.value.effect)
    }
}

private class FakeAuthenticationRepository(
    private val logoutResult: Result<Unit> = Result.success(Unit),
) : AuthenticationRepository {

    var logoutCalls: Int = 0
        private set

    override val currentUser: Flow<User?> = flowOf(null)

    override suspend fun access(email: String, password: String) = Unit

    override suspend fun register(email: String, password: String) = Unit

    override suspend fun logout() {
        logoutCalls++
        logoutResult.getOrThrow()
    }
}
