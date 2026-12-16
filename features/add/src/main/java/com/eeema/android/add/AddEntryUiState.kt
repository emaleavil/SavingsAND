package com.eeema.android.add

import androidx.compose.runtime.Stable
import com.eeema.android.domain.model.CurrencyInfo
import com.eeema.android.domain.model.TransactionDate
import com.eeema.android.domain.model.TransactionType

@Stable
internal data class AddEntryUiState(
    val type: TransactionType = TransactionType.EXPENSE,
    val description: String = "",
    val amountInput: String = "",
    val selectedDate: TransactionDate? = null,
    val currency: CurrencyInfo = CurrencyInfo(code = "EUR", symbol = "€", fractionDigits = 2),
    val decimalSeparator: Char = ',',
    val descriptionTouched: Boolean = false,
    val amountTouched: Boolean = false,
    val dateTouched: Boolean = false,
    val isDatePickerOpen: Boolean = false,
    val isSaving: Boolean = false,
    val effect: AddEntryUiEffect? = null,
) {
    val amountMinor: Long?
        get() = AmountInputFormatter.parseMinor(
            input = amountInput,
            fractionDigits = currency.fractionDigits,
            decimalSeparator = decimalSeparator,
        )

    val descriptionError: AddEntryFieldError?
        get() {
            if (!descriptionTouched) return null
            val trimmed = description.trim()
            return when {
                trimmed.isEmpty() -> AddEntryFieldError.DescriptionRequired
                trimmed.length > DESCRIPTION_MAX_LENGTH -> AddEntryFieldError.DescriptionTooLong
                else -> null
            }
        }

    val amountError: AddEntryFieldError?
        get() {
            if (!amountTouched) return null
            val minor = amountMinor
            return when {
                amountInput.isBlank() -> AddEntryFieldError.AmountRequired
                minor == null || minor <= 0L -> AddEntryFieldError.AmountInvalid
                else -> null
            }
        }

    val dateError: AddEntryFieldError?
        get() = if (dateTouched && selectedDate == null) AddEntryFieldError.DateRequired else null

    val isValid: Boolean
        get() {
            val trimmed = description.trim()
            val hasValidDescription =
                trimmed.isNotEmpty() && trimmed.length <= DESCRIPTION_MAX_LENGTH
            val hasValidAmount = (amountMinor ?: 0L) > 0L
            val hasDate = selectedDate != null
            return hasValidDescription && hasValidAmount && hasDate && !isSaving
        }

    companion object {
        const val DESCRIPTION_MAX_LENGTH: Int = 100
    }
}
