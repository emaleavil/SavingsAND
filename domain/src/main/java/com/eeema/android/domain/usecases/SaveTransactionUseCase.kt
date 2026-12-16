package com.eeema.android.domain.usecases

import com.eeema.android.domain.model.NewTransaction
import com.eeema.android.domain.model.SaveTransactionError
import com.eeema.android.domain.model.SaveTransactionException
import com.eeema.android.domain.repository.TransactionRepository

class SaveTransactionUseCase(
    private val repository: TransactionRepository,
) {

    suspend operator fun invoke(transaction: NewTransaction): Result<Unit> {
        val normalized = transaction.copy(description = transaction.description.trim())
        val validationError = validate(normalized)
        if (validationError != null) {
            return Result.failure(SaveTransactionException(validationError))
        }
        return repository.save(normalized)
    }

    private fun validate(transaction: NewTransaction): SaveTransactionError? = when {
        transaction.description.isBlank() -> SaveTransactionError.Unknown
        transaction.description.length > DESCRIPTION_MAX_LENGTH -> SaveTransactionError.Unknown
        transaction.amount.valueMinor <= 0L -> SaveTransactionError.Unknown
        transaction.amount.currency.isBlank() -> SaveTransactionError.Unknown
        !isValidDate(transaction.date) -> SaveTransactionError.Unknown
        else -> null
    }

    private fun isValidDate(date: com.eeema.android.domain.model.TransactionDate): Boolean {
        if (date.month !in 1..MAX_MONTH || date.year < MIN_YEAR) return false
        val maxDay = daysInMonth(date.month, date.year) ?: return false
        return date.day in 1..maxDay
    }

    private fun daysInMonth(month: Int, year: Int): Int? = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> null
    }

    private fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    companion object {
        const val DESCRIPTION_MAX_LENGTH: Int = 100
        private const val MIN_YEAR: Int = 2000
        private const val MAX_MONTH: Int = 12
    }
}
