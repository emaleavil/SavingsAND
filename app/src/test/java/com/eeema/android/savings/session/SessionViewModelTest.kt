package com.eeema.android.savings.session

import androidx.lifecycle.ViewModel
import com.eeema.android.domain.model.User
import com.eeema.android.domain.repository.AuthenticationRepository
import com.eeema.android.domain.usecases.ObserveSessionUseCase
import com.eeema.android.savings.startup.StartupState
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SessionViewModelTest {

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
        val viewModel = SessionViewModel(ObserveSessionUseCase(FakeAuthenticationRepository()))

        assertEquals(StartupState.Loading, viewModel.state.value)
    }

    @Test
    fun `emits authenticated when there is a user`() = runTest(dispatcher) {
        val repository = FakeAuthenticationRepository(
            currentUser = User(id = "user-id", email = "user@email.com"),
        )
        val viewModel = SessionViewModel(ObserveSessionUseCase(repository))

        advanceUntilIdle()

        assertEquals(StartupState.Authenticated, viewModel.state.value)
    }

    @Test
    fun `emits unauthenticated when there is no user`() = runTest(dispatcher) {
        val repository = FakeAuthenticationRepository()
        val viewModel = SessionViewModel(ObserveSessionUseCase(repository))

        advanceUntilIdle()

        assertEquals(StartupState.Unauthenticated, viewModel.state.value)
    }

    @Test
    fun `reacts to logout while observing`() = runTest(dispatcher) {
        val repository = FakeAuthenticationRepository(
            currentUser = User(id = "user-id", email = "user@email.com"),
        )
        val viewModel = SessionViewModel(ObserveSessionUseCase(repository))
        advanceUntilIdle()
        assertEquals(StartupState.Authenticated, viewModel.state.value)

        repository.currentUserFlow.value = null
        advanceUntilIdle()

        assertEquals(StartupState.Unauthenticated, viewModel.state.value)
    }

    @Test
    fun `returns the same owner for the same state`() = runTest(dispatcher) {
        val viewModel = SessionViewModel(ObserveSessionUseCase(FakeAuthenticationRepository()))

        assertSame(
            viewModel.ownerFor(StartupState.Authenticated),
            viewModel.ownerFor(StartupState.Authenticated),
        )
        assertSame(
            viewModel.ownerFor(StartupState.Unauthenticated),
            viewModel.ownerFor(StartupState.Unauthenticated),
        )
        assertNull(viewModel.ownerFor(StartupState.Loading))
    }

    @Test
    fun `returns a different owner per state`() = runTest(dispatcher) {
        val viewModel = SessionViewModel(ObserveSessionUseCase(FakeAuthenticationRepository()))

        assertNotSame(
            viewModel.ownerFor(StartupState.Authenticated),
            viewModel.ownerFor(StartupState.Unauthenticated),
        )
    }

    @Test
    fun `clears the outgoing session store on dispose`() = runTest(dispatcher) {
        val repository = FakeAuthenticationRepository(
            currentUser = User(id = "user-id", email = "user@email.com"),
        )
        val viewModel = SessionViewModel(ObserveSessionUseCase(repository))
        advanceUntilIdle()
        val owner = checkNotNull(viewModel.ownerFor(StartupState.Authenticated))
        val tracked = TrackedViewModel()
        owner.viewModelStore.put(KEY, tracked)

        repository.currentUserFlow.value = null
        advanceUntilIdle()

        viewModel.onSessionGraphDisposed(StartupState.Authenticated)

        assertTrue(tracked.wasCleared)
    }

    @Test
    fun `keeps the current session store on dispose`() = runTest(dispatcher) {
        val repository = FakeAuthenticationRepository(
            currentUser = User(id = "user-id", email = "user@email.com"),
        )
        val viewModel = SessionViewModel(ObserveSessionUseCase(repository))
        advanceUntilIdle()
        val owner = checkNotNull(viewModel.ownerFor(StartupState.Authenticated))
        val tracked = TrackedViewModel()
        owner.viewModelStore.put(KEY, tracked)

        viewModel.onSessionGraphDisposed(StartupState.Authenticated)

        assertFalse(tracked.wasCleared)
    }

    private class TrackedViewModel : ViewModel() {

        var wasCleared: Boolean = false
            private set

        override fun onCleared() {
            wasCleared = true
        }
    }

    private companion object {
        const val KEY = "entry"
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
