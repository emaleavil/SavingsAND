package com.eeema.android.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eeema.android.domain.model.NewTransaction
import com.eeema.android.domain.model.TransactionDate
import com.eeema.android.domain.repository.CurrencyProvider
import com.eeema.android.domain.usecases.SaveTransactionUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.DecimalFormatSymbols
import java.util.Locale

internal class AddEntryViewModel(
    private val saveTransactionUseCase: SaveTransactionUseCase,
    currencyProvider: CurrencyProvider,
) : ViewModel() {

    private val _state = MutableStateFlow(
        AddEntryUiState(
            currency = currencyProvider.getCurrentCurrency(),
            decimalSeparator = DecimalFormatSymbols.getInstance(Locale.getDefault()).decimalSeparator,
        ),
    )
    val state: StateFlow<AddEntryUiState> = _state.asStateFlow()

    fun onEvent(event: AddEntryUiEvent) {
        when (event) {
            is AddEntryUiEvent.OnTypeChanged -> _state.update { it.copy(type = event.type) }
            is AddEntryUiEvent.OnDescriptionChanged -> onDescriptionChanged(event.value)
            is AddEntryUiEvent.OnAmountChanged -> onAmountChanged(event.value)
            is AddEntryUiEvent.OnDateSelected -> onDateSelected(event.date)
            AddEntryUiEvent.OnDateClicked -> _state.update { it.copy(isDatePickerOpen = true) }
            AddEntryUiEvent.OnDateDismissed -> _state.update {
                it.copy(isDatePickerOpen = false, dateTouched = true)
            }

            AddEntryUiEvent.OnSaveClicked -> submit()
            AddEntryUiEvent.OnConsumeEffect -> _state.update { it.copy(effect = null) }
        }
    }

    private fun onDescriptionChanged(value: String) {
        val limited = value.take(AddEntryUiState.DESCRIPTION_MAX_LENGTH)
        _state.update { it.copy(description = limited, descriptionTouched = true) }
    }

    private fun onAmountChanged(value: String) {
        _state.update { current ->
            current.copy(
                amountInput = AmountInputFormatter.sanitize(
                    raw = value,
                    fractionDigits = current.currency.fractionDigits,
                    decimalSeparator = current.decimalSeparator,
                ),
                amountTouched = true,
            )
        }
    }

    private fun onDateSelected(date: TransactionDate) {
        _state.update {
            it.copy(
                selectedDate = date,
                isDatePickerOpen = false,
                dateTouched = true,
            )
        }
    }

    private fun submit() {
        val current = _state.value
        val selectedDate = current.selectedDate
        val amountMinor = current.amountMinor
        val description = current.description.trim()

        if (!isSubmittable(current, description, selectedDate, amountMinor)) {
            _state.update {
                it.copy(
                    descriptionTouched = true,
                    amountTouched = true,
                    dateTouched = true,
                )
            }
            return
        }

        val transaction = NewTransaction(
            description = description,
            date = requireNotNull(selectedDate),
            amount = com.eeema.android.domain.model.MoneyAmount(
                valueMinor = requireNotNull(amountMinor),
                currency = current.currency.code,
            ),
            type = current.type,
        )

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            saveTransactionUseCase(transaction)
                .onSuccess {
                    _state.update { it.copy(isSaving = false, effect = AddEntryUiEffect.Close) }
                }
                .onFailure { throwable ->
                    _state.update {
                        it.copy(
                            isSaving = false,
                            effect = AddEntryUiEffect.ShowError(throwable.toAddEntryError()),
                        )
                    }
                }
        }
    }

    private fun isSubmittable(
        state: AddEntryUiState,
        description: String,
        selectedDate: TransactionDate?,
        amountMinor: Long?,
    ): Boolean {
        val hasValidDescription = description.isNotEmpty() &&
                description.length <= AddEntryUiState.DESCRIPTION_MAX_LENGTH
        val hasValidAmount = (amountMinor ?: 0L) > 0L
        return !state.isSaving && hasValidDescription && selectedDate != null && hasValidAmount
    }
}
