package com.eeema.android.savings.session

import androidx.lifecycle.ViewModel
import com.eeema.android.savings.startup.StartupState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionStoresTest {

    private val stores = SessionStores()

    @Test
    fun `returns the same owner for the same state`() {
        assertSame(
            stores.ownerFor(StartupState.Authenticated),
            stores.ownerFor(StartupState.Authenticated),
        )
        assertSame(
            stores.ownerFor(StartupState.Unauthenticated),
            stores.ownerFor(StartupState.Unauthenticated),
        )
    }

    @Test
    fun `returns a different owner per state`() {
        assertNotSame(
            stores.ownerFor(StartupState.Authenticated),
            stores.ownerFor(StartupState.Unauthenticated),
        )
    }

    @Test
    fun `has no owner while loading`() {
        assertNull(stores.ownerFor(StartupState.Loading))
    }

    @Test
    fun `clears the view models of every state`() {
        val authenticatedOwner = checkNotNull(stores.ownerFor(StartupState.Authenticated))
        val unauthenticatedOwner = checkNotNull(stores.ownerFor(StartupState.Unauthenticated))
        val authenticatedViewModel = TrackedViewModel()
        val unauthenticatedViewModel = TrackedViewModel()
        authenticatedOwner.viewModelStore.put(KEY, authenticatedViewModel)
        unauthenticatedOwner.viewModelStore.put(KEY, unauthenticatedViewModel)

        stores.clearAll()

        assertTrue(authenticatedViewModel.wasCleared)
        assertTrue(unauthenticatedViewModel.wasCleared)
    }

    @Test
    fun `clears only the requested state`() {
        val authenticatedOwner = checkNotNull(stores.ownerFor(StartupState.Authenticated))
        val unauthenticatedOwner = checkNotNull(stores.ownerFor(StartupState.Unauthenticated))
        val authenticatedViewModel = TrackedViewModel()
        val unauthenticatedViewModel = TrackedViewModel()
        authenticatedOwner.viewModelStore.put(KEY, authenticatedViewModel)
        unauthenticatedOwner.viewModelStore.put(KEY, unauthenticatedViewModel)

        stores.clear(StartupState.Authenticated)

        assertTrue(authenticatedViewModel.wasCleared)
        assertFalse(unauthenticatedViewModel.wasCleared)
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
