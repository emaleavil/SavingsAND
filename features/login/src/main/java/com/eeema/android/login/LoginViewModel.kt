package com.eeema.android.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
) : ViewModel() {

    private var _state: MutableStateFlow<LoginUiState> = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onEvent(event: LoginUiEvent) {
        when (event) {
            is LoginUiEvent.OnSubmit -> {
                _state.update { it.copy(isLoading = true) }
                submit(event.email, event.password, event.type)
            }

            is LoginUiEvent.OnConsumeEffect -> _state.update { it.copy(effect = null) }
        }
    }

    private fun submit(email: String, password: String, type: LoginType) {
        viewModelScope.launch {
            val result = when (type) {
                LoginType.SignUp -> signUpUseCase(email, password)
                LoginType.SignIn -> signInUseCase(email, password)
            }
            result
                .onSuccess {
                    _state.update {
                        it.copy(isLoading = false, effect = LoginUiEffect.NavigateToHome)
                    }
                }
                .onFailure { throwable ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            effect = LoginUiEffect.ShowError(throwable.toLoginError()),
                        )
                    }
                }
        }
    }
}
