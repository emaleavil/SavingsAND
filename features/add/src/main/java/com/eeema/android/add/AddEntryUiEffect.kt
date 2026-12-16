package com.eeema.android.add

internal sealed interface AddEntryUiEffect {
    data class ShowError(val error: AddEntryError) : AddEntryUiEffect
    data object Close : AddEntryUiEffect
}
