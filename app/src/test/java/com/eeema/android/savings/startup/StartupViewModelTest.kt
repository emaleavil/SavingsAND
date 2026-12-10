package com.eeema.android.savings.startup

import com.eeema.android.domain.model.User
import com.eeema.android.domain.repository.AuthenticationRepository
import com.eeema.android.domain.usecases.ObserveSessionUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StartupViewModelTest {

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
    fun `starts as loading before the session is observed`() = runTest(dispatcher) {
        val viewModel = StartupViewModel(ObserveSessionUseCase(FakeAuthenticationRepository()))

        assertEquals(StartupState.Loading, viewModel.state.value)
    }

    @Test
    fun `emits authenticated when there is a user`() = runTest(dispatcher) {
        val repository = FakeAuthenticationRepository(
            currentUser = User(id = "user-id", email = "user@email.com"),
        )
        val viewModel = StartupViewModel(ObserveSessionUseCase(repository))

        advanceUntilIdle()

        assertEquals(StartupState.Authenticated, viewModel.state.value)
    }

    @Test
    fun `emits unauthenticated when there is no user`() = runTest(dispatcher) {
        val viewModel = StartupViewModel(ObserveSessionUseCase(FakeAuthenticationRepository()))

        advanceUntilIdle()

        assertEquals(StartupState.Unauthenticated, viewModel.state.value)
    }

    @Test
    fun `reacts to logout while observing`() = runTest(dispatcher) {
        val repository = FakeAuthenticationRepository(
            currentUser = User(id = "user-id", email = "user@email.com"),
        )
        val viewModel = StartupViewModel(ObserveSessionUseCase(repository))
        advanceUntilIdle()
        assertEquals(StartupState.Authenticated, viewModel.state.value)

        repository.currentUserFlow.value = null
        advanceUntilIdle()

        assertEquals(StartupState.Unauthenticated, viewModel.state.value)
    }
}

private class FakeAuthenticationRepository(
    currentUser: User? = null,
) : AuthenticationRepository {

    val currentUserFlow = MutableStateFlow(currentUser)

    override val currentUser: Flow<User?> = currentUserFlow

    override suspend fun access(email: String, password: String) = Unit

    override suspend fun register(email: String, password: String) = Unit

    override suspend fun logout() = Unit
}
