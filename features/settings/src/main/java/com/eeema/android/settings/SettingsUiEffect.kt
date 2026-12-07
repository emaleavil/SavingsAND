package com.eeema.android.settings

import androidx.annotation.StringRes

internal sealed interface SettingsUiEffect {
    data object NavigateToSignIn : SettingsUiEffect
    data class ShowError(@get:StringRes val messageRes: Int) : SettingsUiEffect
}
