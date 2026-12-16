package com.eeema.android.add

import com.eeema.android.domain.model.TransactionDate
import com.eeema.android.domain.model.TransactionType

internal sealed interface AddEntryUiEvent {
    data class OnTypeChanged(val type: TransactionType) : AddEntryUiEvent
    data class OnDescriptionChanged(val value: String) : AddEntryUiEvent
    data class OnAmountChanged(val value: String) : AddEntryUiEvent
    data class OnDateSelected(val date: TransactionDate) : AddEntryUiEvent
    data object OnDateClicked : AddEntryUiEvent
    data object OnDateDismissed : AddEntryUiEvent
    data object OnSaveClicked : AddEntryUiEvent
    data object OnConsumeEffect : AddEntryUiEvent
}
