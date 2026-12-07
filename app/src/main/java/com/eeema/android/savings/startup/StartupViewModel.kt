package com.eeema.android.savings.startup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eeema.android.domain.usecases.ObserveSessionUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

internal class StartupViewModel(
    observeSession: ObserveSessionUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<StartupState>(StartupState.Loading)
    val state: StateFlow<StartupState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val user = observeSession().first()
            _state.value = if (user != null) {
                StartupState.Authenticated
            } else {
                StartupState.Unauthenticated
            }
        }
    }
}
