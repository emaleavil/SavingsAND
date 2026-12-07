package com.eeema.android.settings

import androidx.compose.runtime.Stable

@Stable
internal data class SettingsUiState(
    val isLoading: Boolean = false,
    val effect: SettingsUiEffect? = null,
)
