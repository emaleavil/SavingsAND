package com.eeema.android.savings.session

import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import com.eeema.android.savings.startup.StartupState

/**
 * Owns one [ViewModelStore] per session graph.
 *
 * Navigation 3 keeps one store per entry inside the [ViewModelStore] it is given, keyed by the
 * entry's stable content key. Handing it the Activity store would therefore let entry ViewModels
 * outlive the session that created them. These stores give each session graph its own store and
 * clear it when the session ends, so every login starts from a clean slate.
 *
 * This is held by the Activity's single [SessionViewModel], not registered as a Koin singleton:
 * its lifetime must be the Activity's lifetime.
 *
 * See `docs/adr/0001-session-scoped-viewmodel-stores.md` and `docs/adr/0002-single-activity-viewmodel.md`.
 */
internal class SessionStores {

    private val authenticated = SessionStore()
    private val unauthenticated = SessionStore()

    fun ownerFor(state: StartupState): ViewModelStoreOwner? = when (state) {
        StartupState.Authenticated -> authenticated
        StartupState.Unauthenticated -> unauthenticated
        StartupState.Loading -> null
    }

    fun clear(state: StartupState) {
        ownerFor(state)?.viewModelStore?.clear()
    }

    fun clearAll() {
        authenticated.viewModelStore.clear()
        unauthenticated.viewModelStore.clear()
    }
}

private class SessionStore : ViewModelStoreOwner {
    override val viewModelStore: ViewModelStore = ViewModelStore()
}
