package com.eeema.android.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eeema.android.domain.usecases.ObserveSessionUseCase
import com.eeema.android.domain.usecases.SignInUseCase
import com.eeema.android.domain.usecases.SignUpUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class LoginViewModel(
    private val signInUseCase: SignInUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val observeSession: ObserveSessionUseCase,
) : ViewModel() {

    private var _state: MutableStateFlow<LoginUiState> = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeSession().collect { user ->
                if (user != null) {
                    _state.update {
                        it.copy(isLoading = false, effect = LoginUiEffect.NavigateToHome)
                    }
                }
            }
        }
    }

    fun onEvent(event: LoginUiEvent) {
        when (event) {
            is LoginUiEvent.OnSubmit -> {
                _state.update { it.copy(isLoading = true) }
                when (event.type) {
                    LoginType.SignUp -> register(event.email, event.password)
                    LoginType.SignIn -> access(event.email, event.password)
                }
            }

            is LoginUiEvent.OnConsumeEffect -> _state.update { it.copy(effect = null) }
        }
    }

    private fun register(email: String, password: String) {
        viewModelScope.launch {
            signUpUseCase(email, password).onFailure {
                _state.update {
                    it.copy(
                        isLoading = false,
                        effect = LoginUiEffect.ShowError("Something went wrong. Please try again."),
                    )
                }
            }
        }
    }

    private fun access(email: String, password: String) {
        viewModelScope.launch {
            signInUseCase(email, password).onFailure {
                _state.update {
                    it.copy(
                        isLoading = false,
                        effect = LoginUiEffect.ShowError("Something went wrong. Please try again."),
                    )
                }
            }
        }
    }
}
