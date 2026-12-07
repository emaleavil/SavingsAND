package com.eeema.android.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eeema.android.domain.usecases.LogoutUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class SettingsViewModel(
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    fun onLogout() {
        if (_state.value.isLoading) return
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            logoutUseCase()
                .onSuccess {
                    _state.update {
                        it.copy(isLoading = false, effect = SettingsUiEffect.NavigateToSignIn)
                    }
                }
                .onFailure {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            effect = SettingsUiEffect.ShowError(R.string.settings_logout_error),
                        )
                    }
                }
        }
    }

    fun onConsumeEffect() {
        _state.update { it.copy(effect = null) }
    }
}
