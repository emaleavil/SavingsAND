package com.eeema.android.savings.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import com.eeema.android.savings.startup.StartupState

/**
 * Owns one [ViewModelStore] per session graph.
 *
 * Navigation 3 keeps one store per entry inside the [ViewModelStore] it is given, keyed by the
 * entry's stable content key. Handing it the Activity store would therefore let entry ViewModels
 * outlive the session that created them. This holder gives each session graph its own store and
 * clears it when the session ends, so every login starts from a clean slate.
 *
 * See `docs/adr/0001-session-scoped-viewmodel-stores.md`.
 */
internal class SessionScopesViewModel : ViewModel() {

    private val authenticated = SessionStore()
    private val unauthenticated = SessionStore()

    fun ownerFor(state: StartupState): ViewModelStoreOwner? = when (state) {
        StartupState.Authenticated -> authenticated
        StartupState.Unauthenticated -> unauthenticated
        StartupState.Loading -> null
    }

    internal fun clearAll() {
        authenticated.viewModelStore.clear()
        unauthenticated.viewModelStore.clear()
    }

    override fun onCleared() {
        clearAll()
    }
}

private class SessionStore : ViewModelStoreOwner {
    override val viewModelStore: ViewModelStore = ViewModelStore()
}
