package com.eeema.android.login

internal sealed interface LoginUiEffect {
    data class ShowError(val error: LoginError) : LoginUiEffect
}
