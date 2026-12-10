package com.eeema.android.savings.startup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eeema.android.domain.usecases.ObserveSessionUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

internal class StartupViewModel(
    observeSession: ObserveSessionUseCase,
) : ViewModel() {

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
}
