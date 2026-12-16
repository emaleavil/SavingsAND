package com.eeema.android.savings.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewModelScope
import com.eeema.android.domain.usecases.ObserveSessionUseCase
import com.eeema.android.savings.startup.StartupState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * The single ViewModel owned by `MainActivity`.
 *
 * It observes the authentication session and owns the two session-scoped ViewModel stores through
 * [SessionStores]. Keeping both concerns in one Activity-scoped ViewModel avoids a second facade
 * with the exact same lifetime.
 *
 * See `docs/adr/0001-session-scoped-viewmodel-stores.md` and `docs/adr/0002-single-activity-viewmodel.md`.
 */
internal class SessionViewModel(
    observeSession: ObserveSessionUseCase,
) : ViewModel() {

    private val stores = SessionStores()

    val state: StateFlow<StartupState> = observeSession()
        .map { user ->
            if (user != null) {
                StartupState.Authenticated
            } else {
                StartupState.Unauthenticated
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = StartupState.Loading,
        )

    fun ownerFor(state: StartupState): ViewModelStoreOwner? = stores.ownerFor(state)

    /**
     * Called when a session graph leaves composition. The outgoing store is cleared only if the
     * session has already moved on; a rotation keeps the same state and preserves the store.
     */
    fun onSessionGraphDisposed(sessionState: StartupState) {
        if (state.value != sessionState) {
            stores.clear(sessionState)
        }
    }

    override fun onCleared() {
        stores.clearAll()
        super.onCleared()
    }
}
