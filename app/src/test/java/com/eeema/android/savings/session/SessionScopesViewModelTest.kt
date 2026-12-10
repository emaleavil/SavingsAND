package com.eeema.android.savings.session

import androidx.lifecycle.ViewModel
import com.eeema.android.savings.startup.StartupState
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionScopesViewModelTest {

    private val viewModel = SessionScopesViewModel()

    @Test
    fun `returns the same owner for the same state`() {
        assertSame(
            viewModel.ownerFor(StartupState.Authenticated),
            viewModel.ownerFor(StartupState.Authenticated),
        )
        assertSame(
            viewModel.ownerFor(StartupState.Unauthenticated),
            viewModel.ownerFor(StartupState.Unauthenticated),
        )
    }

    @Test
    fun `returns a different owner per state`() {
        assertNotSame(
            viewModel.ownerFor(StartupState.Authenticated),
            viewModel.ownerFor(StartupState.Unauthenticated),
        )
    }

    @Test
    fun `has no owner while loading`() {
        assertNull(viewModel.ownerFor(StartupState.Loading))
    }

    @Test
    fun `clears the view models of every state`() {
        val authenticatedOwner = checkNotNull(viewModel.ownerFor(StartupState.Authenticated))
        val unauthenticatedOwner = checkNotNull(viewModel.ownerFor(StartupState.Unauthenticated))
        val authenticatedViewModel = TrackedViewModel()
        val unauthenticatedViewModel = TrackedViewModel()
        authenticatedOwner.viewModelStore.put(KEY, authenticatedViewModel)
        unauthenticatedOwner.viewModelStore.put(KEY, unauthenticatedViewModel)

        viewModel.clearAll()

        assertTrue(authenticatedViewModel.wasCleared)
        assertTrue(unauthenticatedViewModel.wasCleared)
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
